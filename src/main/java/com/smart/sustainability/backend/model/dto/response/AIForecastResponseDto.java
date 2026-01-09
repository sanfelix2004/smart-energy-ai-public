package com.smart.sustainability.backend.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO risposta AI forecast con consumo stimato, picchi orari e suggerimenti
 * ottimizzazione.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIForecastResponseDto {
    private Double totalEstimatedConsumptionKwh;
    private List<PeakDto> hourlyPeaks;
    private String explanation;
    private List<String> suggestions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PeakDto {
        private Integer hour;
        private Double expectedKw;
    }
}
