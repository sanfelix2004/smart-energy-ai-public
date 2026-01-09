package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.model.dto.response.ConsumptionForecastResponseDto;

public interface AIConsumptionService {

    String analyzeConsumptionTrend(SolarAggregateDto data, String periodType);

    ConsumptionForecastResponseDto getConsumptionForecast();
}
