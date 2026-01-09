package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.SolarEnergyController;
import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;
import com.smart.sustainability.backend.service.SolarEnergyService;
import com.smart.sustainability.backend.service.SolarSimulationService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(Constants.ENERGY_BASE_PATH + Constants.SOLAR_BASE_PATH)
/**
 * Controller per i dati grezzi solari.
 * Usato meno spesso, serve per leggere o scrivere letture puntuali del
 * fotovoltaico
 * (es. se avessimo un sensore IoT reale collegato).
 */
public class SolarEnergyControllerImpl implements SolarEnergyController {

    private final SolarEnergyService solarEnergyService;
    private final SolarSimulationService solarSimulationService;

    @Override
    @GetMapping(Constants.SOLAR_RANGE_PATH)
    public ResponseEntity<List<SolarEnergyReadingDto>> getRange(
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {

        return ResponseEntity.ok(
                solarEnergyService.getRangeForCurrentUser(from, to));
    }

    @Override
    @GetMapping(Constants.SOLAR_SIMULATE_CURRENT)
    public ResponseEntity<SolarEnergyReadingDto> simulateNow() {
        return ResponseEntity.ok(solarSimulationService.simulateCurrentProduction());
    }

    @Override
    @GetMapping(Constants.SOLAR_SIMULATE_24H)
    public ResponseEntity<List<SolarEnergyReadingDto>> simulateNext24h() {
        return ResponseEntity.ok(solarSimulationService.simulateNext24Hours());
    }
}
