package com.smart.sustainability.backend.model.dto;

import lombok.*;

/**
 * DTO configurazione abitazione: potenza contrattuale, fotovoltaico, batteria e
 * geolocalizzazione.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeSettingsDto {

    private double maxPowerKw;

    private boolean solarEnabled;
    private double solarPeakKw;

    private boolean batteryEnabled;
    private double batteryCapacityKwh;
    private double batteryChargeLevelKwh;

    private String addressCountry;
    private String addressRegion;
    private String addressProvince;
    private String addressCity;
    private String addressPostalCode;
    private Double solarLatitude;
    private Double solarLongitude;
    private double solarTiltDegrees;
    private double solarAzimuthDegrees;

}