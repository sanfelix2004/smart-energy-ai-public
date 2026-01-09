package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.response.FvCurrentProductionResponseDto;
import com.smart.sustainability.backend.model.dto.response.FvForecastResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

public interface SolarForecastController {

    @GetMapping("/current-production")
    ResponseEntity<FvCurrentProductionResponseDto> getCurrentProduction();

    @GetMapping("/forecast")
    ResponseEntity<FvForecastResponseDto> getForecast(@RequestParam(defaultValue = "72") int days);
}
