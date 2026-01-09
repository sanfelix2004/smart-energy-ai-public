package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.SolarSelfConsumptionController;
import com.smart.sustainability.backend.model.dto.SolarSelfConsumptionDto;
import com.smart.sustainability.backend.service.SolarSelfConsumptionService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(Constants.ENERGY_BASE_PATH +
        Constants.SOLAR_BASE_PATH +
        Constants.SOLAR_SELF_CONSUMPTION_PATH)
/**
 * Controller Autoconsumo.
 * Mostra i dati su quanto si è risparmiato usano l'energia del sole invece che
 * comprarla dalla rete.
 */
public class SolarSelfConsumptionControllerImpl implements SolarSelfConsumptionController {

    private final SolarSelfConsumptionService service;

    @Override
    @GetMapping
    public ResponseEntity<SolarSelfConsumptionDto> getCurrentSelfConsumption() {
        return ResponseEntity.ok(
                service.calculateCurrentSelfConsumption());
    }
}
