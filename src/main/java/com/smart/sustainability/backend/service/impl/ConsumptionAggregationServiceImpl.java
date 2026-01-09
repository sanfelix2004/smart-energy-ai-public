package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.model.entity.HomeConsumptionReading;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.HomeConsumptionReadingRepository;
import com.smart.sustainability.backend.service.ConsumptionAggregationService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.AggregateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
/**
 * Servizio per aggregare i dati dei consumi domestici.
 * Serve a preparare i dati per i grafici: prende le letture grezze e le
 * raggruppa
 * per ora, giorno o mese, gestendo anche i problemi di fuso orario.
 */
public class ConsumptionAggregationServiceImpl implements ConsumptionAggregationService {

    private final HomeConsumptionReadingRepository repository;
    private final UserService userService;

    @Override
    public SolarAggregateDto aggregateDaily() {
        User user = userService.getAuthenticatedUser();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = now.withHour(23).withMinute(59).withSecond(59);

        // Recupero le letture precise dal database
        List<HomeConsumptionReading> readings = repository.findByUserAndTimestampBetweenOrderByTimestampAsc(user, start,
                end);

        // Uso una TreeMap per tenere ordinate le date e unire lo "scheletro" delle ore
        // con le letture reali
        java.util.TreeMap<LocalDateTime, HomeConsumptionReading> timeline = new java.util.TreeMap<>();

        // 1. Riempio lo "scheletro" (dalle 00:00 alle 23:00) per avere l'asse completo
        for (int hour = 0; hour < 24; hour++) {
            LocalDateTime skeletonTime = now.withHour(hour).withMinute(0).withSecond(0).withNano(0);
            timeline.put(skeletonTime, null);
        }

        // 2. Sovrappongo le letture vere (Eventi)
        for (HomeConsumptionReading r : readings) {
            // Arrotondo al minuto per evitare casini nel grafico ma mantenere la precisione
            LocalDateTime timeKey = r.getTimestamp().withSecond(0).withNano(0);
            timeline.put(timeKey, r);
        }

        List<String> labels = new ArrayList<>();
        List<Double> energy = new ArrayList<>();
        List<Double> power = new ArrayList<>();

        for (java.util.Map.Entry<LocalDateTime, HomeConsumptionReading> entry : timeline.entrySet()) {
            LocalDateTime ts = entry.getKey();
            HomeConsumptionReading r = entry.getValue();

            String label = ts.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            labels.add(label);

            if (r != null) {
                energy.add(r.getEnergyKwh());
                power.add(r.getPowerKw());
            } else {
                // Se non c'è il dato metto null così il grafico capisce che è un buco (o lo
                // collega se attivo spanGaps)
                energy.add(null);
                power.add(null);
            }
        }

        return SolarAggregateDto.builder()
                .labels(labels)
                .energyKwh(energy)
                .avgPowerKw(power)
                .build();
    }

    @Override
    public SolarAggregateDto aggregateMonthly() {
        User user = userService.getAuthenticatedUser();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        int daysInMonth = now.toLocalDate().lengthOfMonth();
        LocalDateTime end = now.withDayOfMonth(daysInMonth).toLocalDate().atTime(23, 59, 59);

        List<Object[]> raw = repository.aggregateDaily(user, start, end);
        return AggregateMapper.mapWithNullFill(raw, 1, daysInMonth);
    }

    @Override
    public SolarAggregateDto aggregateYearly() {
        User user = userService.getAuthenticatedUser();
        List<Object[]> raw = repository.aggregateYearly(user);
        return AggregateMapper.mapWithNullFill(raw, 1, 12);
    }

    @Override
    public void seedMockDataIfEmpty() {
        User user = userService.getAuthenticatedUser();
        if (repository.count() > 0)
            return;

        LocalDateTime start = LocalDateTime.now().minusYears(1).withDayOfMonth(1).withHour(0);
        List<HomeConsumptionReading> readings = new ArrayList<>();
        Random rand = new Random();

        while (start.isBefore(LocalDateTime.now())) {

            double powerKw = 0.2 + (2.8 * rand.nextDouble());

            if (start.getHour() > 18 && start.getHour() < 22) {
                powerKw += 1.5;
            }

            readings.add(HomeConsumptionReading.builder()
                    .user(user)
                    .timestamp(start)
                    .powerKw(powerKw)
                    .energyKwh(powerKw)
                    .build());

            start = start.plusHours(1);
        }

        repository.saveAll(readings);
    }

}
