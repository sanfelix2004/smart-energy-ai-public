package com.smart.sustainability.backend.model.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO lettura fotovoltaico con timestamp, potenza prodotta e flag simulazione.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolarEnergyReadingDto {

    private LocalDateTime timestamp;

    private double powerKw;

    private double energyKwh;

    private boolean simulated;
}
