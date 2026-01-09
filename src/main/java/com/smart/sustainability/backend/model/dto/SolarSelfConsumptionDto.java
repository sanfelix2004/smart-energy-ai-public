package com.smart.sustainability.backend.model.dto;

import lombok.*;

/**
 * DTO autoconsumo fotovoltaico con bilancio produzione/consumo, import/export
 * rete e percentuali.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolarSelfConsumptionDto {

    private double productionKw;
    private double consumptionKw;

    private double selfConsumptionKw;
    private double gridImportKw;
    private double gridExportKw;

    private double selfConsumptionPercentage;
    private double solarCoveragePercentage;
}
