package com.smart.sustainability.backend.scheduler;

import com.smart.sustainability.backend.model.entity.Device;
import com.smart.sustainability.backend.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeviceSafetyScheduler {

    private final DeviceRepository deviceRepository;
    private final EnergyHistoryScheduler energyHistoryScheduler;

    /**
     * Ciclo di controllo di sicurezza: gira ogni minuto.
     * Controlla se qualche dispositivo acceso ha superato il tempo limite.
     * Se sì, lo spegne subito per evitare sprechi o pericoli.
     */
    @Scheduled(fixedRate = 60000)
    public void checkSafetyCutoffs() {
        List<Device> activeDevices = deviceRepository.findByActiveTrue();

        for (Device device : activeDevices) {
            if (device.getLastSwitchedOn() == null) {
                // Se non c'è il timestamp (magari dati vecchi), salto per non fare danni.
                continue;
            }

            if (device.getApplianceType() == null)
                continue;

            int maxMinutes = device.getApplianceType().getSafetyCutoffMinutes();

            // Se è negativo o zero, vuol dire che non c'è limite (tipo il Frigo).
            if (maxMinutes <= 0)
                continue;

            long minutesOn = ChronoUnit.MINUTES.between(device.getLastSwitchedOn(), LocalDateTime.now());

            if (minutesOn > maxMinutes) {
                log.warn(
                        "SAFETY CUTOFF ATTIVATO: Il dispositivo '{}' (Tipo: {}) è acceso da {} minuti (Limite: {}). Lo spengo.",
                        device.getName(), device.getApplianceType(), minutesOn, maxMinutes);

                // Spengo brutalmente
                device.setActive(false);
                device.updateCurrentPower();
                deviceRepository.save(device);

                // Registro lo spegnimento nel grafico
                energyHistoryScheduler.recordForUser(device.getOwner(), true);
            }
        }
    }
}
