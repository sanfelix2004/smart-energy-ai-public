package com.smart.sustainability.backend.utils;

import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.request.CreateDeviceRequest;
import com.smart.sustainability.backend.model.entity.Device;
import com.smart.sustainability.backend.model.entity.User;

public class DeviceMapper {

    public static DeviceDto toDto(Device d) {
        return DeviceDto.builder()
                .id(d.getId())
                .name(d.getName())
                .code(d.getCode())
                .unit(d.getUnit())
                .active(d.isActive())
                .applianceType(d.getApplianceType())
                .nominalPowerW(d.getNominalPowerW())
                .standbyPowerW(d.getStandbyPowerW())
                .currentPowerW(d.getCurrentPowerW())
                .avgDailyUsageMinutes(d.getAvgDailyUsageMinutes())
                .concurrentAllowed(d.isConcurrentAllowed())
                .priority(d.getPriority())
                .build();
    }


    public static Device toEntity(CreateDeviceRequest request, User owner) {
        return Device.builder()
                .name(request.getName())
                .code(request.getCode())
                .unit(request.getUnit())
                .applianceType(request.getApplianceType())
                .owner(owner)
                .active(false)
                .build();
    }
}