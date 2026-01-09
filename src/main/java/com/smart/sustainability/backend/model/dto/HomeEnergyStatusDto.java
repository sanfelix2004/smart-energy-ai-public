package com.smart.sustainability.backend.model.dto;

import lombok.*;

import java.util.List;

/**
 * DTO stato energetico casa: consumo totale, margine disponibile, flag limiti e
 * dispositivi attivi.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeEnergyStatusDto {

    private int totalConsumptionW;
    private double maxPowerKw;
    private int remainingMarginW;

    private boolean nearLimit;
    private boolean overLimit;

    private List<DeviceDto> activeDevices;
    private List<DeviceDto> allDevices;

    private HomeSettingsDto settings;
}
