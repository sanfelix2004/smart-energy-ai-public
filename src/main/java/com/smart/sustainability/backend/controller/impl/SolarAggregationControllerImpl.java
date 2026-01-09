package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.SolarAggregationController;
import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.service.SolarAggregationService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(Constants.ENERGY_BASE_PATH +
        Constants.SOLAR_BASE_PATH +
        Constants.SOLAR_AGGREGATE_BASE)
/**
 * Api per i grafici fotovoltaici.
 * Restituisce i dati di produzione solare aggregati per disegnare i grafici
 * "Produzione" nella dashboard.
 */
public class SolarAggregationControllerImpl implements SolarAggregationController {

    private final SolarAggregationService service;

    @Override
    @GetMapping(Constants.SOLAR_AGGREGATE_DAY)
    public ResponseEntity<SolarAggregateDto> daily() {
        return ResponseEntity.ok(service.aggregateDaily());
    }

    @Override
    @GetMapping(Constants.SOLAR_AGGREGATE_MONTH)
    public ResponseEntity<SolarAggregateDto> monthly() {
        return ResponseEntity.ok(service.aggregateMonthly());
    }

    @Override
    @GetMapping(Constants.SOLAR_AGGREGATE_YEAR)
    public ResponseEntity<SolarAggregateDto> yearly() {
        return ResponseEntity.ok(service.aggregateYearly());
    }
}
