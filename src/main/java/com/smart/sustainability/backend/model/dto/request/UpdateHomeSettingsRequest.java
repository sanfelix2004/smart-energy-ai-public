package com.smart.sustainability.backend.model.dto.request;

import lombok.Data;

@Data
public class UpdateHomeSettingsRequest {

    private Double maxPowerKw;

    private Boolean solarEnabled;
    private Double solarPeakKw;

    private Boolean batteryEnabled;
    private Double batteryCapacityKwh;

    private String addressCountry;
    private String addressRegion;
    private String addressProvince;
    private String addressCity;
    private String addressPostalCode;
    private Double solarLatitude;
    private Double solarLongitude;
    private Double solarTiltDegrees;
    private Double solarAzimuthDegrees;

}