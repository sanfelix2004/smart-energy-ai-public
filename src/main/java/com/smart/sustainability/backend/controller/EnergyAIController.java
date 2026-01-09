package com.smart.sustainability.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static com.smart.sustainability.backend.utils.Constants.*;

@RequestMapping(AI_ENERGY_BASE_PATH)
public interface EnergyAIController {

    @GetMapping(AI_ENERGY_ADVICE_PATH)
    String advice();

    @GetMapping(AI_ENERGY_RISKS_PATH)
    String risks();

    @GetMapping(AI_ENERGY_ANALYSIS_PATH)
    String analysis();
}
