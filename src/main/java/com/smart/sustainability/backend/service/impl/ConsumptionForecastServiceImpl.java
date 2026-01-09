package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.NotFoundException;
import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;
import com.smart.sustainability.backend.model.dto.response.ConsumptionForecastResponseDto;
import com.smart.sustainability.backend.model.entity.HomeConsumptionReading;
import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.HomeConsumptionReadingRepository;
import com.smart.sustainability.backend.repository.HomeSettingsRepository;
import com.smart.sustainability.backend.service.ConsumptionForecastService;
import com.smart.sustainability.backend.service.EnergyStatusService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.service.DeviceService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
/**
 * Calcola le previsioni dei consumi futuri.
 * Usa i dati storici delle ultime settimane per stimare quanto consumerà la
 * casa nelle prossime 24 ore,
 * considerando anche i picchi abituali.
 */
@Slf4j
public class ConsumptionForecastServiceImpl implements ConsumptionForecastService {

    private final UserService userService;
    private final HomeConsumptionReadingRepository consumptionRepository;
    private final HomeSettingsRepository homeSettingsRepository;
    private final EnergyStatusService energyStatusService;
    private final DeviceService deviceService;

    private static final int HISTORY_DAYS_WINDOW = 2;
    private static final double EQUIVALENT_USAGE_HOURS = 9.0;
    private static final double PEAK_THRESHOLD_KW = 2.0;
    private static final double TEMPORAL_DECAY_DAYS = 7.0;

    @Override
    public ConsumptionForecastResponseDto calculate24hForecast() {
        User user = userService.getAuthenticatedUser();
        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        double maxContractPowerKw = settings.getMaxPowerKw() > 0 ? settings.getMaxPowerKw() : 3.0;
        double maxDailyEnergyKwh = maxContractPowerKw * EQUIVALENT_USAGE_HOURS;

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusDays(HISTORY_DAYS_WINDOW);

        List<HomeConsumptionReading> rawReadings = consumptionRepository
                .findByUserAndTimestampBetweenOrderByTimestampAsc(user, start, now);

        log.info("Forecast using {} historical readings from last {} days",
                rawReadings != null ? rawReadings.size() : 0, HISTORY_DAYS_WINDOW);

        int readingsCount = (rawReadings != null) ? rawReadings.size() : 0;
        HomeEnergyStatusDto currentStatus = energyStatusService.getCurrentStatusForUser();
        List<DeviceDto> activeDevices = currentStatus.getActiveDevices();

        List<DeviceDto> allConfiguredDevices = deviceService.findAll();

        boolean hasHistoricalData = readingsCount >= 24;
        // boolean hasConfiguredDevices = !allConfiguredDevices.isEmpty(); // removed
        // logic

        // NUOVO VINCOLO: Richiediamo almeno 1 lettura per evitare errori, ma
        // permettiamo l'analisi immediata
        // se l'utente è impaziente.
        if (readingsCount < 1) {
            log.warn("No historical data available yet. Waiting for first reading.");
            return buildInsufficientDataResponse();
        }

        log.info("Forecast conditions met: {} configured devices, {} historical readings",
                allConfiguredDevices.size(), readingsCount);

        Map<Integer, Double> baselineProfile = hasHistoricalData
                ? calculateWeightedMedianProfile(rawReadings, now)
                : new HashMap<>();

        double deviceBaselineKw = calculateDeviceBaseline(allConfiguredDevices);
        log.info("Device baseline (fixed for all hours): {:.3f} kW", deviceBaselineKw);

        int currentHour = now.getHour();

        List<ConsumptionForecastResponseDto.HourlyConsumptionDto> forecast = new ArrayList<>();
        List<ConsumptionForecastResponseDto.PeakHourDto> peaks = new ArrayList<>();
        double totalKwhRaw = 0;

        for (int i = 0; i < 24; i++) {
            int targetHour = (currentHour + i) % 24;

            double historicalBaselineKw = baselineProfile.getOrDefault(targetHour, 0.0);

            double activeDeviceBoostKw = 0.0;
            if (i < 2) {
                activeDeviceBoostKw = calculateRealisticDeviceContribution(activeDevices, i);
            }

            double powerKw = historicalBaselineKw + deviceBaselineKw + activeDeviceBoostKw;

            if (i < 3) {
                log.info("Hour {}: historical={:.3f} + devices={:.3f} + activeBoost={:.3f} = {:.3f} kW",
                        targetHour, historicalBaselineKw, deviceBaselineKw, activeDeviceBoostKw, powerKw);
            }

            powerKw = Math.min(powerKw, maxContractPowerKw);

            double energyKwh = powerKw;
            totalKwhRaw += energyKwh;

            forecast.add(new ConsumptionForecastResponseDto.HourlyConsumptionDto(targetHour, round(powerKw)));

            if (powerKw > (maxContractPowerKw * 0.80)) {
                peaks.add(new ConsumptionForecastResponseDto.PeakHourDto(
                        targetHour,
                        round(powerKw),
                        String.format("Prossimo al limite contrattuale (%.1f kW)", maxContractPowerKw)));
            } else if (powerKw > PEAK_THRESHOLD_KW) {
                peaks.add(
                        new ConsumptionForecastResponseDto.PeakHourDto(targetHour, round(powerKw), "Consumo elevato"));
            }
        }

        double totalKwhFinal = totalKwhRaw;
        if (totalKwhRaw > maxDailyEnergyKwh) {
            log.warn("Energy cap applied: {} kWh -> {} kWh (contract: {} kW)",
                    totalKwhRaw, maxDailyEnergyKwh, maxContractPowerKw);

            double scaleFactor = maxDailyEnergyKwh / totalKwhRaw;
            totalKwhFinal = maxDailyEnergyKwh;

            for (ConsumptionForecastResponseDto.HourlyConsumptionDto h : forecast) {
                h.setExpectedKw(round(h.getExpectedKw() * scaleFactor));
            }
        }

        return ConsumptionForecastResponseDto.builder()
                .status("OK")
                .hourlyForecast(forecast)
                .totalKwh24h(round(totalKwhFinal))
                .peakHours(filterTopCriticalPeaks(peaks, maxContractPowerKw))
                .explanation(buildExplanation(totalKwhFinal, maxDailyEnergyKwh, activeDevices.size()))
                .build();
    }

    private List<ConsumptionForecastResponseDto.PeakHourDto> filterTopCriticalPeaks(
            List<ConsumptionForecastResponseDto.PeakHourDto> allPeaks,
            double maxContractPowerKw) {

        if (allPeaks.isEmpty())
            return allPeaks;

        double criticalThreshold = maxContractPowerKw * 0.80;

        allPeaks.sort((p1, p2) -> Double.compare(p2.getExpectedKw(), p1.getExpectedKw()));

        List<ConsumptionForecastResponseDto.PeakHourDto> topPeaks = allPeaks.stream()
                .limit(5)
                .collect(Collectors.toCollection(ArrayList::new));

        topPeaks.sort((p1, p2) -> Integer.compare(p1.getHour(), p2.getHour()));

        return topPeaks;
    }

    private Map<Integer, Double> calculateWeightedMedianProfile(List<HomeConsumptionReading> readings,
            LocalDateTime now) {
        Map<Integer, List<WeightedPower>> hourlyData = new HashMap<>();

        for (HomeConsumptionReading r : readings) {
            int hour = r.getTimestamp().getHour();
            long daysAgo = ChronoUnit.DAYS.between(r.getTimestamp().toLocalDate(), now.toLocalDate());

            double weight = Math.exp(-daysAgo / TEMPORAL_DECAY_DAYS);

            hourlyData.computeIfAbsent(hour, k -> new ArrayList<>())
                    .add(new WeightedPower(r.getPowerKw(), weight));
        }

        Map<Integer, Double> result = new HashMap<>();
        for (Map.Entry<Integer, List<WeightedPower>> entry : hourlyData.entrySet()) {
            result.put(entry.getKey(), calculateWeightedMedian(entry.getValue()));
        }

        return result;
    }

    private double calculateWeightedMedian(List<WeightedPower> values) {
        if (values.isEmpty())
            return 0.5;

        values.sort(Comparator.comparingDouble(WeightedPower::getPower));

        double totalWeight = values.stream().mapToDouble(WeightedPower::getWeight).sum();
        double halfWeight = totalWeight / 2.0;

        double cumulativeWeight = 0.0;
        for (WeightedPower wp : values) {
            cumulativeWeight += wp.getWeight();
            if (cumulativeWeight >= halfWeight) {
                return wp.getPower();
            }
        }

        return values.get(values.size() / 2).getPower();
    }

    private double calculateDeviceBaseline(List<DeviceDto> allDevices) {
        double totalDailyEnergyKwh = 0.0;

        for (DeviceDto device : allDevices) {
            if (device.getApplianceType() == null) {
                log.warn("Device {} has no ApplianceType, skipping from baseline", device.getName());
                continue;
            }

            int nominalPowerW = device.getApplianceType().getNominalPowerW();
            int avgDailyUsageMinutes = device.getApplianceType().getAvgDailyUsageMinutes();
            double dutyCycle = device.getApplianceType().getDutyCycle();

            double deviceDailyEnergyKwh = (nominalPowerW / 1000.0)
                    * (avgDailyUsageMinutes / 60.0)
                    * dutyCycle;

            totalDailyEnergyKwh += deviceDailyEnergyKwh;

            log.debug("Device {}: {}W, {}min/day, dutyCycle={} → {:.3f} kWh/day",
                    device.getName(), nominalPowerW, avgDailyUsageMinutes, dutyCycle, deviceDailyEnergyKwh);
        }

        double avgHourlyPowerKw = totalDailyEnergyKwh / 24.0;

        log.info("Device baseline calculation: {} devices, {:.2f} kWh/day → {:.3f} kW/hour average",
                allDevices.size(), totalDailyEnergyKwh, avgHourlyPowerKw);

        return avgHourlyPowerKw;
    }

    private double calculateRealisticDeviceContribution(List<DeviceDto> devices, int hoursFromNow) {
        double contribution = 0.0;

        for (DeviceDto d : devices) {
            int usageMin = d.getAvgDailyUsageMinutes() != null
                    ? d.getAvgDailyUsageMinutes()
                    : (d.getApplianceType() != null ? d.getApplianceType().getAvgDailyUsageMinutes() : 60);

            double dutyCycle = d.getApplianceType() != null
                    ? d.getApplianceType().getDutyCycle()
                    : 0.70;

            double usageHours = usageMin / 60.0;

            double probability = hoursFromNow == 0 ? 1.0
                    : (hoursFromNow < usageHours ? Math.max(0.2, 1.0 - (hoursFromNow / usageHours)) : 0.0);

            double powerKw = (d.getCurrentPowerW() / 1000.0) * dutyCycle * probability;
            contribution += powerKw;
        }

        return contribution;
    }

    private ConsumptionForecastResponseDto buildInsufficientDataResponse() {
        return ConsumptionForecastResponseDto.builder()
                .status("INSUFFICIENT_DATA")
                .explanation(
                        "Non ho ancora dati storici. Assicurati di avere dispositivi attivi e attendi il primo aggiornamento orario.")
                .totalKwh24h(0)
                .hourlyForecast(new ArrayList<>())
                .peakHours(new ArrayList<>())
                .build();
    }

    private String buildExplanation(double total, double cap, int deviceCount) {
        return String.format(
                "Previsione basata su mediana robusta (%d giorni, peso temporale). " +
                        "Dispositivi attivi (%d) con duty cycle reale. Energy cap: %.1f kWh/giorno.",
                HISTORY_DAYS_WINDOW, deviceCount, cap);
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static class WeightedPower {
        private final double power;
        private final double weight;

        public WeightedPower(double power, double weight) {
            this.power = power;
            this.weight = weight;
        }

        public double getPower() {
            return power;
        }

        public double getWeight() {
            return weight;
        }
    }
}
