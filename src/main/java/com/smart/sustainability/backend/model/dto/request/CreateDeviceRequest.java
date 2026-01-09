package com.smart.sustainability.backend.model.dto.request;

import com.smart.sustainability.backend.model.enums.ApplianceType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDeviceRequest {

    private String name;
    private String code;
    private String unit;

    private ApplianceType applianceType;
}