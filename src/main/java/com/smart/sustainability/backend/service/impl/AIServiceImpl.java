package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.AIProcessingException;
import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;
import com.smart.sustainability.backend.service.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import static com.smart.sustainability.backend.utils.Constants.AI_GENERATION_FAILED;

@Service
@RequiredArgsConstructor
/**
 * Servizio generico per integrare l'Intelligenza Artificiale.
 * Gestisce la comunicazione di base con il modello LLM (es. invia prompt,
 * riceve risposte)
 * usando Spring AI.
 */
public class AIServiceImpl implements AIService {

    private final ChatClient chat;

    @Override
    public String generateEnergyAdvice(HomeEnergyStatusDto s) {
        return ask(buildAdvicePrompt(s));
    }

    @Override
    public String detectRisks(HomeEnergyStatusDto s) {
        return ask(buildRiskPrompt(s));
    }

    @Override
    public String fullAnalysis(HomeEnergyStatusDto s) {
        return ask(buildFullPrompt(s));
    }

    private String ask(String prompt) {
        try {
            return chat.prompt()
                    .user(prompt)
                    .call()
                    .content();

        } catch (Exception e) {
            throw new AIProcessingException(AI_GENERATION_FAILED + ": " + e.getMessage());
        }
    }

    private String listDevices(HomeEnergyStatusDto status) {
        return status.getActiveDevices().stream()
                .map(d -> "- %s (%dW, tipo=%s)".formatted(
                        d.getName(),
                        d.getCurrentPowerW(),
                        d.getApplianceType()))
                .collect(Collectors.joining("\n"));
    }

    private String buildAdvicePrompt(HomeEnergyStatusDto s) {
        double loadPercentage = (s.getTotalConsumptionW() / (s.getMaxPowerKw() * 1000.0)) * 100;

        return """
                CONTESTO CRITICO:
                Sei un consulente energetico. DEVI adattare il tono e i suggerimenti al CARICO REALE.

                DATI SISTEMA:
                - Consumo attuale: %d W
                - Limite contrattuale: %.1f kW (%.0f W)
                - Margine residuo: %d W
                - Percentuale carico: %.1f%%

                Dispositivi attivi:
                %s

                REGOLE OBBLIGATORIE (NON NEGOZIABILI):

                1. Se carico < 60%% del limite (ZONA VERDE):
                   → Tono RASSICURANTE
                   → NON suggerire di spegnere nulla
                   → Dire che il consumo è sotto controllo
                   → Opzionale: informare su margine disponibile
                   Esempio: "Consumo sotto controllo. Hai ancora %.0f W di margine disponibile."

                2. Se carico 60-80%% del limite (ZONA GIALLA):
                   → Tono INFORMATIVO con cautela
                   → Menzionare scenario potenziale se si accendono altri dispositivi
                   → NO azioni immediate richieste
                   Esempio: "Margine residuo limitato. Evita di accendere carichi pesanti contemporaneamente."

                3. Se carico > 80%% del limite (ZONA ROSSA):
                   → Tono DIRETTIVO
                   → Suggerire azioni concrete (spegnere dispositivo specifico)
                   → Priorità: dispositivi a bassa priorità o non essenziali
                   Esempio: "Carico critico. Valuta di spegnere %s per evitare sovraccarichi."

                4. Se carico > 95%% del limite (ZONA CRITICA):
                   → AVVISO URGENTE
                   → Azione immediata richiesta
                   Esempio: "ATTENZIONE: Rischio distacco imminente. Spegni immediatamente %s."

                VINCOLI DI STILE:
                - Tono professionale, NO battute, NO "please", NO informalità
                - Max 2 frasi brevi
                - Coerente con i dati reali
                - Mai suggerire di spegnere se il carico è basso

                RISPOSTA (max 2 frasi):
                """
                .formatted(
                        s.getTotalConsumptionW(),
                        s.getMaxPowerKw(),
                        s.getMaxPowerKw() * 1000.0,
                        (long) s.getRemainingMarginW(), // %d accepts int/long
                        loadPercentage,
                        listDevices(s),
                        (double) s.getRemainingMarginW(), // %.0f requires double
                        s.getActiveDevices().isEmpty() ? "un dispositivo" : s.getActiveDevices().get(0).getName(),
                        s.getActiveDevices().isEmpty() ? "un dispositivo" : s.getActiveDevices().get(0).getName());
    }

    private String buildRiskPrompt(HomeEnergyStatusDto s) {
        return """
                Risposta breve (max 2 frasi).
                Valuta solo rischio immediato.

                consumo=%dW, limite=%.1fkW, margine=%dW

                Indica:
                - pericolo SI/NO
                - cosa spegnere subito
                """
                .formatted(
                        s.getTotalConsumptionW(),
                        s.getMaxPowerKw(),
                        s.getRemainingMarginW());
    }

    private String buildFullPrompt(HomeEnergyStatusDto s) {
        return """
                Genera una sintesi breve (3 frasi max).
                Dati: %dW su %.1fkW, margine=%dW.

                Includi:
                - spreco principale
                - azione più efficace
                - nota ironica brevissima
                """
                .formatted(
                        s.getTotalConsumptionW(),
                        s.getMaxPowerKw(),
                        s.getRemainingMarginW());
    }
}
