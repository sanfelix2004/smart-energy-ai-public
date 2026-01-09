package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.request.FvCurrentProductionRequestDto;
import com.smart.sustainability.backend.model.dto.request.FvForecastRequestDto;
import com.smart.sustainability.backend.model.dto.response.FvCurrentProductionResponseDto;
import com.smart.sustainability.backend.model.dto.response.FvForecastResponseDto;

public interface SolarForecastService {
    FvCurrentProductionResponseDto getCurrentProduction(FvCurrentProductionRequestDto request);

    FvForecastResponseDto getForecast(FvForecastRequestDto request);
}
