package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.response.ConsumptionForecastResponseDto;
import org.springframework.http.ResponseEntity;
import java.util.Map;

public interface AIConsumptionController {

    ResponseEntity<Map<String, String>> analyze(String period);

    ResponseEntity<ConsumptionForecastResponseDto> getForecast();
}
