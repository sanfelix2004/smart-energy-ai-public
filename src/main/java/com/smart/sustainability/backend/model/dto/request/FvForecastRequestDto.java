package com.smart.sustainability.backend.model.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FvForecastRequestDto {
    private int days; // 24, 48, 72
}
