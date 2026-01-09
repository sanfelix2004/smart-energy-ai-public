package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.ConsumptionAggregationController;
import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.service.ConsumptionAggregationService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
/**
 * Api per i grafici dei consumi.
 * Fornisce i dati aggregati (giornalieri o mensili) pronti per essere disegnati
 * dai grafici nel frontend.
 */
@RequestMapping(Constants.ENERGY_BASE_PATH + Constants.CONSUMPTION_BASE_PATH + Constants.CONSUMPTION_AGGREGATE_PATH)
public class ConsumptionAggregationControllerImpl implements ConsumptionAggregationController {

    private final ConsumptionAggregationService service;

    @Override
    @GetMapping(Constants.PATH_DAY)
    public ResponseEntity<SolarAggregateDto> daily() {
        return ResponseEntity.ok(service.aggregateDaily());
    }

    @Override
    @GetMapping(Constants.PATH_MONTH)
    public ResponseEntity<SolarAggregateDto> monthly() {
        return ResponseEntity.ok(service.aggregateMonthly());
    }

    @Override
    @GetMapping(Constants.PATH_YEAR)
    public ResponseEntity<SolarAggregateDto> yearly() {
        return ResponseEntity.ok(service.aggregateYearly());
    }

    @PostMapping(Constants.SEED_PATH)
    public void seed() {
        service.seedMockDataIfEmpty();
    }
}
