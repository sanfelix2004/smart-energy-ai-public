package com.smart.sustainability.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;
import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.model.dto.response.ConsumptionForecastResponseDto;
import com.smart.sustainability.backend.model.entity.AIAnalysisLog;
import com.smart.sustainability.backend.repository.AIAnalysisLogRepository;
import com.smart.sustainability.backend.service.AIConsumptionService;
import com.smart.sustainability.backend.service.ConsumptionForecastService;
import com.smart.sustainability.backend.service.EnergyStatusService;
import com.smart.sustainability.backend.service.HomeSettingsService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.AIUtils;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
/**
 * Implementazione del servizio che si occupa di analizzare i consumi tramite
 * l'IA.
 * Qui chiamiamo l'API di un LLM (come ChatGPT o Gemini) per farci dire se
 * stiamo
 * sprecando energia e come risparmiare.
 */
public class AIConsumptionServiceImpl implements AIConsumptionService {

        private final ChatClient chat;
        private final EnergyStatusService energyStatusService;
        private final HomeSettingsService homeSettingsService;
        private final ConsumptionForecastService consumptionForecastService;
        private final AIAnalysisLogRepository analysisLogRepository;
        private final UserService userService;
        private final ObjectMapper objectMapper;

        @Override
        public String analyzeConsumptionTrend(SolarAggregateDto data, String periodType) {
                if (data == null || data.getEnergyKwh() == null || data.getEnergyKwh().isEmpty()) {
                        return Constants.AI_CONSUMPTION_NO_DATA;
                }

                // Controllo se ci sono dati veri (non nulli e maggiori di 0)
                boolean hasData = data.getEnergyKwh().stream()
                                .anyMatch(v -> v != null && v > 0.001);

                if (!hasData) {
                        return Constants.AI_CONSUMPTION_NO_DATA;
                }

                // Recupero la potenza in tempo reale
                double currentPowerW = energyStatusService.getCurrentStatusForUser()
                                .getTotalConsumptionW();

                String prompt = buildPrompt(data, periodType, currentPowerW);

                try {
                        String aiResponse = chat.prompt()
                                        .user(prompt)
                                        .call()
                                        .content();

                        // Salvo lo storico (il "Puttanaio" :D)
                        analysisLogRepository.save(AIAnalysisLog.builder()
                                        .user(userService.getAuthenticatedUser())
                                        .periodType(periodType)
                                        .inputContextSummary(String.format("Period: %s, RealTime: %.2fW", periodType,
                                                        currentPowerW))
                                        .aiResponse(aiResponse)
                                        .build());

                        return aiResponse;

                } catch (Exception e) {
                        // Stampo l'errore completo
                        e.printStackTrace();
                        return String.format("Impossibile completare l'analisi: %s. Riprova più tardi.",
                                        e.getMessage());
                }
        }

        private String buildPrompt(SolarAggregateDto data, String periodType, double currentPowerW) {

                // Sommo tutto stando attento ai null
                double total = data.getEnergyKwh().stream()
                                .filter(v -> v != null)
                                .mapToDouble(Double::doubleValue)
                                .sum();

                // Media sicura
                long count = data.getEnergyKwh().stream().filter(v -> v != null).count();
                double avg = count > 0 ? total / count : 0.0;

                // Massimo sicuro
                double max = data.getEnergyKwh().stream()
                                .filter(v -> v != null)
                                .mapToDouble(Double::doubleValue)
                                .max().orElse(0.0);

                // Genero il trend senza far scoppiare tutto
                String trend = IntStream.range(0, data.getLabels().size())
                                .filter(i -> i < data.getEnergyKwh().size())
                                .mapToObj(i -> {
                                        String label = data.getLabels().get(i);
                                        Double val = data.getEnergyKwh().get(i);
                                        return String.format("%s: %s",
                                                        label != null ? label : "?",
                                                        val != null ? String.format("%.2fkWh", val) : "N/A");
                                })
                                .collect(Collectors.joining(", "));

                return Constants.AI_CONSUMPTION_PROMPT_TEMPLATE.formatted(periodType,
                                total, avg, max, trend, currentPowerW);
        }

        @Override
        public ConsumptionForecastResponseDto getConsumptionForecast() {
                ConsumptionForecastResponseDto forecast = consumptionForecastService.calculate24hForecast();

                if ("INSUFFICIENT_DATA".equals(forecast.getStatus())) {
                        return forecast;
                }

                HomeEnergyStatusDto currentStatus = energyStatusService.getCurrentStatusForUser();
                HomeSettingsDto settings = homeSettingsService.getForCurrentUser();

                String activeDevices = currentStatus.getActiveDevices().stream()
                                .map(d -> d.getName() + " (" + d.getCurrentPowerW() + "W)")
                                .collect(Collectors.joining(", "));

                String historySummary = "Totale previsto: " + forecast.getTotalKwh24h() + " kWh";
                String dayOfWeek = LocalDateTime.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ITALY);

                String prompt = Constants.AI_CONSUMPTION_FORECAST_PROMPT_TEMPLATE.formatted(
                                historySummary,
                                settings.getMaxPowerKw(),
                                settings.isSolarEnabled(),
                                settings.isBatteryEnabled(),
                                (int) currentStatus.getTotalConsumptionW(),
                                activeDevices,
                                dayOfWeek);

                try {
                        String response = chat.prompt()
                                        .user(prompt)
                                        .call()
                                        .content();

                        ConsumptionForecastResponseDto aiContent = objectMapper.readValue(AIUtils.extractJson(response),
                                        ConsumptionForecastResponseDto.class);

                        forecast.setExplanation(aiContent.getExplanation());
                        forecast.setSuggestions(aiContent.getSuggestions());

                        return forecast;

                } catch (Exception e) {
                        forecast.setExplanation("AI non disponibile. Visualizzazione dati grezzi.");
                        return forecast;
                }
        }
}
