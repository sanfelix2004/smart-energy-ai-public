package com.smart.sustainability.backend.utils;

import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;
import com.smart.sustainability.backend.model.entity.SolarEnergyReading;

public class SolarEnergyMapper {

    public static SolarEnergyReadingDto toDto(SolarEnergyReading e) {
        return SolarEnergyReadingDto.builder()
                .timestamp(e.getTimestamp())
                .powerKw(e.getPowerKw())
                .energyKwh(e.getEnergyKwh())
                .simulated(e.isSimulated())
                .build();
    }
}
