package com.smart.sustainability.backend.model.dto.request;

import com.smart.sustainability.backend.model.enums.ApplianceType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDeviceRequest {

    private String name;
    private String unit;

    private Boolean active;

    private ApplianceType applianceType;
}