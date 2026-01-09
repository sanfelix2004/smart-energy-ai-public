package com.smart.sustainability.backend.scheduler;

import com.smart.sustainability.backend.model.entity.Device;
import com.smart.sustainability.backend.model.entity.HomeConsumptionReading;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.DeviceRepository;
import com.smart.sustainability.backend.repository.HomeConsumptionReadingRepository;
import com.smart.sustainability.backend.repository.UserRepository;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler registrazione consumo orario per tutti gli utenti. Esecuzione ogni
 * ora (CRON).
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class EnergyHistoryScheduler {

    private final DeviceRepository deviceRepository;
    private final HomeConsumptionReadingRepository consumptionRepository;
    private final UserRepository userRepository;

    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    public void onStartup() {
        log.info("Triggering initial consumption recording on startup...");
        recordHourlyConsumption();
    }

    @Scheduled(cron = Constants.CRON_HOURLY)
    public void recordHourlyConsumption() {
        log.info("Starting hourly consumption recording...");
        List<User> users = userRepository.findAll();

        for (User user : users) {
            try {
                recordForUser(user, false);
            } catch (Exception e) {
                log.error("Failed to record consumption for user {}", user.getEmail(), e);
            }
        }
        log.info("Hourly consumption recording finished.");
    }

    public void recordForUser(User user, boolean isEvent) {
        List<Device> devices = deviceRepository.findByOwner(user);
        int totalWatts = devices.stream()
                .filter(Device::isActive)
                .mapToInt(Device::getCurrentPowerW)
                .sum();

        double powerKw = totalWatts / 1000.0;

        LocalDateTime timestamp;
        if (isEvent) {
            timestamp = LocalDateTime.now();
        } else {
            timestamp = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }

        HomeConsumptionReading reading;

        if (isEvent) {
            reading = HomeConsumptionReading.builder()
                    .user(user)
                    .timestamp(timestamp)
                    .build();
        } else {
            List<HomeConsumptionReading> readings = consumptionRepository.findByUserAndTimestamp(user, timestamp);

            if (readings.isEmpty()) {
                reading = HomeConsumptionReading.builder()
                        .user(user)
                        .timestamp(timestamp)
                        .build();
            } else {
                reading = readings.get(0);

                if (readings.size() > 1) {
                    log.warn("Found {} duplicate readings for user {} at {}. Cleaning up...",
                            readings.size(), user.getEmail(), timestamp);
                    for (int i = 1; i < readings.size(); i++) {
                        consumptionRepository.delete(readings.get(i));
                    }
                }
            }
        }

        reading.setPowerKw(powerKw);
        reading.setEnergyKwh(powerKw);
        consumptionRepository.save(reading);
    }
}
