package com.smart.sustainability.backend.utils;

import com.smart.sustainability.backend.model.dto.HomeConsumptionDto;
import com.smart.sustainability.backend.model.entity.HomeConsumptionReading;

public class HomeConsumptionMapper {

    public static HomeConsumptionDto toDto(HomeConsumptionReading e) {
        return HomeConsumptionDto.builder()
                .id(e.getId())
                .timestamp(e.getTimestamp())
                .powerKw(e.getPowerKw())
                .energyKwh(e.getEnergyKwh())
                .build();
    }
}
