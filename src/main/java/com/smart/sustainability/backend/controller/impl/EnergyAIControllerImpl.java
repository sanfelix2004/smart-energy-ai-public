package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.EnergyAIController;
import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;
import com.smart.sustainability.backend.service.AIService;
import com.smart.sustainability.backend.service.EnergyStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.smart.sustainability.backend.utils.Constants.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(AI_ENERGY_BASE_PATH)
/**
 * Controller per la dashboard AI.
 * Fornisce lo stato generale del sistema AI (se è attivo, errori, ecc.) e
 * gestisce l'interfaccia principale dell'assistente.
 */
public class EnergyAIControllerImpl implements EnergyAIController {

    private final EnergyStatusService energyStatusService;
    private final AIService aiService;

    @Override
    public String advice() {
        HomeEnergyStatusDto status = energyStatusService.getCurrentStatusForUser();
        return aiService.generateEnergyAdvice(status);
    }

    @Override
    public String risks() {
        HomeEnergyStatusDto status = energyStatusService.getCurrentStatusForUser();
        return aiService.detectRisks(status);
    }

    @Override
    public String analysis() {
        HomeEnergyStatusDto status = energyStatusService.getCurrentStatusForUser();
        return aiService.fullAnalysis(status);
    }
}
