package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;

import java.time.LocalDateTime;
import java.util.List;

public interface SolarEnergyService {

    List<SolarEnergyReadingDto> getRangeForCurrentUser(
            LocalDateTime from,
            LocalDateTime to
    );
}
