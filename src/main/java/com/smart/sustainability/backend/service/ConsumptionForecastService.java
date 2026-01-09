package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.response.ConsumptionForecastResponseDto;

public interface ConsumptionForecastService {

    ConsumptionForecastResponseDto calculate24hForecast();
}
