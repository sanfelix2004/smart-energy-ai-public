package com.smart.sustainability.backend.model.dto.response;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FvForecastResponseDto {
    private List<DailyForecastDto> dailyForecasts;
    private String explanation;
    private Double totalEstimatedProductionKwh;
    private List<String> suggestions;
    private String status; // ZERO_FORECAST, OK

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyForecastDto {
        private String date;
        private double totalEstimatedKwh;
        private List<HourlyProductionDto> hourlyProduction;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HourlyProductionDto {
        private int hour;
        private double expectedKw;
    }
}
