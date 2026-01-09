package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

public interface SolarEnergyController {

    ResponseEntity<List<SolarEnergyReadingDto>> getRange(
            LocalDateTime from,
            LocalDateTime to
    );

    ResponseEntity<SolarEnergyReadingDto> simulateNow();

    ResponseEntity<List<SolarEnergyReadingDto>> simulateNext24h();
}
