package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.repository.HomeSettingsRepository;
import com.smart.sustainability.backend.exceptions.PhotovoltaicNotEnabledException;
import com.smart.sustainability.backend.exceptions.NotFoundException;
import com.smart.sustainability.backend.repository.SolarEnergyReadingRepository;
import com.smart.sustainability.backend.service.SolarAggregationService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.AggregateMapper;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
/**
 * Aggrega i dati di produzione solare per i grafici.
 * Simile a quello dei consumi, prende i dati grezzi del fotovoltaico e li
 * raggruppa temporalmente (ora/giorno) per visualizzarli nella dashboard.
 */
public class SolarAggregationServiceImpl implements SolarAggregationService {

    private final SolarEnergyReadingRepository repository;
    private final UserService userService;
    private final HomeSettingsRepository homeSettingsRepository;

    @Override
    public SolarAggregateDto aggregateDaily() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.toLocalDate().atStartOfDay();
        LocalDateTime end = now.toLocalDate().atTime(23, 59, 59);

        // FIX: Fetch raw data and aggregate in Java to avoid DB timezone mismatches
        List<com.smart.sustainability.backend.model.entity.SolarEnergyReading> readings = repository
                .findByUserAndTimestampBetweenOrderByTimestampAsc(getUser(), start, end);

        // Aggregate by hour (0-23)
        List<Object[]> rows = new java.util.ArrayList<>();
        java.util.Map<Integer, List<Double>> powerMap = new java.util.HashMap<>();
        java.util.Map<Integer, Double> energyMap = new java.util.HashMap<>();

        for (com.smart.sustainability.backend.model.entity.SolarEnergyReading r : readings) {
            int hour = r.getTimestamp().getHour(); // Uses local hour from LocalDateTime
            powerMap.computeIfAbsent(hour, k -> new java.util.ArrayList<>()).add(r.getPowerKw());
            energyMap.merge(hour, r.getEnergyKwh(), Double::sum);
        }

        // Convert to Object[] format expected by mapper: [Hour, SumEnergy, AvgPower]
        for (int h = 0; h < 24; h++) {
            if (powerMap.containsKey(h)) {
                double totalEnergy = energyMap.get(h);
                // Calculate average power for the hour
                double avgPower = powerMap.get(h).stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                rows.add(new Object[] { h, totalEnergy, avgPower });
            }
        }

        // Metto 0.0 di default sennò il grafico si spezza di notte, e invece vogliamo
        // la linea piatta.
        return AggregateMapper.mapWithDefault(rows, 0, 23, 0.0);
    }

    @Override
    public SolarAggregateDto aggregateMonthly() {
        LocalDateTime now = LocalDateTime.now();
        int daysInMonth = now.toLocalDate().lengthOfMonth();
        LocalDateTime start = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        LocalDateTime end = now.withDayOfMonth(daysInMonth).toLocalDate().atTime(23, 59, 59);

        List<Object[]> rows = repository.aggregateDaily(getUser(), start, end);
        return AggregateMapper.mapWithNullFill(rows, 1, daysInMonth);
    }

    @Override
    public SolarAggregateDto aggregateYearly() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.withDayOfYear(1).toLocalDate().atStartOfDay();
        LocalDateTime end = now.withDayOfYear(now.toLocalDate().lengthOfYear()).toLocalDate().atTime(23, 59, 59);

        List<Object[]> rows = repository.aggregateMonthly(getUser(), start, end);
        return AggregateMapper.mapWithNullFill(rows, 1, 12);
    }

    private User getUser() {
        User user = userService.getAuthenticatedUser();
        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));
        if (!settings.isSolarEnabled()) {
            throw new PhotovoltaicNotEnabledException(Constants.SOLAR_NOT_ENABLED);
        }
        return user;
    }
}
