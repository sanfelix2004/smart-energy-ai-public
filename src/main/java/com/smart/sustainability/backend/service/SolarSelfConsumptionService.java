package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.SolarSelfConsumptionDto;

public interface SolarSelfConsumptionService {

    SolarSelfConsumptionDto calculateCurrentSelfConsumption();
}
