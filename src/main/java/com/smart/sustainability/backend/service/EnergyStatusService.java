package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;

public interface EnergyStatusService {

    HomeEnergyStatusDto getCurrentStatusForUser();
}
