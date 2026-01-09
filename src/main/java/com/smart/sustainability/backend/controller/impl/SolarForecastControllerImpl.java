package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.SolarForecastController;
import com.smart.sustainability.backend.model.dto.request.FvCurrentProductionRequestDto;
import com.smart.sustainability.backend.model.dto.request.FvForecastRequestDto;
import com.smart.sustainability.backend.model.dto.response.FvCurrentProductionResponseDto;
import com.smart.sustainability.backend.model.dto.response.FvForecastResponseDto;
import com.smart.sustainability.backend.service.SolarForecastService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Constants.SOLAR_FORECAST_BASE_PATH)
@RequiredArgsConstructor
/**
 * Previsioni Solari.
 * Restituisce i dati delle previsioni di produzione per le prossime 24 ore.
 * Utile per dire all'utente: "Domani c'è sole, aspetta a fare la lavatrice!"
 */
public class SolarForecastControllerImpl implements SolarForecastController {

    private final SolarForecastService solarForecastService;

    @Override
    public ResponseEntity<FvCurrentProductionResponseDto> getCurrentProduction() {
        return ResponseEntity.ok(solarForecastService.getCurrentProduction(new FvCurrentProductionRequestDto()));
    }

    @Override
    public ResponseEntity<FvForecastResponseDto> getForecast(int days) {
        FvForecastRequestDto request = FvForecastRequestDto.builder()
                .days(days)
                .build();
        return ResponseEntity.ok(solarForecastService.getForecast(request));
    }
}
