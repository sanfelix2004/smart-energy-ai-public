package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;

import java.util.List;

public interface SolarSimulationService {

    SolarEnergyReadingDto simulateCurrentProduction();

    List<SolarEnergyReadingDto> simulateNext24Hours();
}
