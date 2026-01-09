package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.SolarSelfConsumptionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

public interface SolarSelfConsumptionController {

    @GetMapping
    ResponseEntity<SolarSelfConsumptionDto> getCurrentSelfConsumption();
}
