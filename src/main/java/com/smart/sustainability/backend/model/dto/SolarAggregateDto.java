package com.smart.sustainability.backend.model.dto;

import lombok.*;

import java.util.List;

/**
 * DTO aggregazione dati fotovoltaici per grafico: labels temporali, energia
 * prodotta e potenza media.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolarAggregateDto {

    private List<String> labels;
    private List<Double> energyKwh;
    private List<Double> avgPowerKw;
}
