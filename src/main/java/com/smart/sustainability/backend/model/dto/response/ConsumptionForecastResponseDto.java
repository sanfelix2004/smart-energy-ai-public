package com.smart.sustainability.backend.model.dto.response;

import lombok.*;
import java.util.List;

/**
 * DTO risposta forecast consumi 24h con dati orari, picchi, totale kWh e
 * suggerimenti AI.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsumptionForecastResponseDto {

    private List<HourlyConsumptionDto> hourlyForecast;
    private double totalKwh24h;
    private List<PeakHourDto> peakHours;
    private String status;

    // AI Enrichment
    private String explanation;
    private List<String> suggestions;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HourlyConsumptionDto {
        private int hour;
        private double expectedKw;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PeakHourDto {
        private int hour;
        private double expectedKw;
        private String cause; // e.g. "Dinner time", "High historical usage" (optional)
    }
}
