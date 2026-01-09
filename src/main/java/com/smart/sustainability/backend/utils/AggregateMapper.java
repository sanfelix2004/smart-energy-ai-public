package com.smart.sustainability.backend.utils;

import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AggregateMapper {

    public static SolarAggregateDto mapWithDefault(List<Object[]> rawData, int min, int max, Double defaultValue) {
        List<String> labels = new ArrayList<>();
        List<Double> energyKwh = new ArrayList<>();
        List<Double> powerKw = new ArrayList<>();

        // 1. Convertiamo i dati raw in una mappa
        Map<Integer, Object[]> dataMap = new HashMap<>();
        if (rawData != null) {
            for (Object[] row : rawData) {
                int index = ((Number) row[0]).intValue();
                dataMap.put(index, row);
            }
        }

        // 2. Iteriamo
        for (int i = min; i <= max; i++) {
            labels.add(generateLabel(i, max));

            if (dataMap.containsKey(i)) {
                Object[] row = dataMap.get(i);
                energyKwh.add(round(((Number) row[1]).doubleValue()));
                powerKw.add(round(((Number) row[2]).doubleValue()));
            } else {
                energyKwh.add(defaultValue);
                powerKw.add(defaultValue);
            }
        }

        return SolarAggregateDto.builder()
                .labels(labels)
                .energyKwh(energyKwh)
                .avgPowerKw(powerKw)
                .build();
    }

    public static SolarAggregateDto mapWithNullFill(List<Object[]> rawData, int min, int max) {
        return mapWithDefault(rawData, min, max, null);
    }

    private static String generateLabel(int index, int max) {
        if (max == 23) {
            return String.format("%02d:00", index); // Formato Orario
        } else if (max <= 31) {
            return String.valueOf(index); // Giorno del mese
        } else if (max == 12) {
            return getMonthLabel(index); // Nome del mese
        }
        return String.valueOf(index);
    }

    private static String getMonthLabel(int month) {
        String[] months = { "", "Gen", "Feb", "Mar", "Apr", "Mag", "Giu", "Lug", "Ago", "Set", "Ott", "Nov", "Dic" };
        return (month >= 1 && month <= 12) ? months[month] : String.valueOf(month);
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
