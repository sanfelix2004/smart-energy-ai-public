package com.smart.sustainability.backend.model.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FvCurrentProductionResponseDto {
    private double currentProductionKw;
    private String weatherCondition;
    private String explanation;
    private String status; // PRODUCING, ZERO_IRRADIANCE
}
