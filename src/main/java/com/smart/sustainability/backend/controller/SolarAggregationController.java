package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import org.springframework.http.ResponseEntity;

public interface SolarAggregationController {

    ResponseEntity<SolarAggregateDto> daily();

    ResponseEntity<SolarAggregateDto> monthly();

    ResponseEntity<SolarAggregateDto> yearly();
}
