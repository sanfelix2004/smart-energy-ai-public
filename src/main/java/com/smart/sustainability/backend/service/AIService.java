package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;

public interface AIService {

    String generateEnergyAdvice(HomeEnergyStatusDto status);

    String detectRisks(HomeEnergyStatusDto status);

    String fullAnalysis(HomeEnergyStatusDto status);
}
