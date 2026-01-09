package com.smart.sustainability.backend.utils;

import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.entity.HomeSettings;

public class HomeSettingsMapper {

    public static HomeSettingsDto toDto(HomeSettings e) {
        return HomeSettingsDto.builder()
                .maxPowerKw(e.getMaxPowerKw())
                .solarEnabled(e.isSolarEnabled())
                .solarPeakKw(e.getSolarPeakKw())
                .batteryEnabled(e.isBatteryEnabled())
                .batteryCapacityKwh(e.getBatteryCapacityKwh())
                .batteryChargeLevelKwh(e.getBatteryChargeLevelKwh())
                .addressCountry(e.getAddressCountry())
                .addressRegion(e.getAddressRegion())
                .addressProvince(e.getAddressProvince())
                .addressCity(e.getAddressCity())
                .addressPostalCode(e.getAddressPostalCode())
                .solarLatitude(e.getSolarLatitude())
                .solarLongitude(e.getSolarLongitude())
                .solarTiltDegrees(e.getSolarTiltDegrees())
                .solarAzimuthDegrees(e.getSolarAzimuthDegrees())
                .build();
    }
}