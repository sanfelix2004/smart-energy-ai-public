package com.smart.sustainability.backend.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO per lettura consumo energetico domestico con timestamp, potenza
 * istantanea e energia cumulata.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HomeConsumptionDto {
    private Long id;
    private LocalDateTime timestamp;
    private Double powerKw;
    private Double energyKwh;
}
