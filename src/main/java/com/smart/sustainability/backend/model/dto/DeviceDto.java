package com.smart.sustainability.backend.model.dto;

import com.smart.sustainability.backend.model.enums.ApplianceType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO per trasferimento dati dispositivo tra controller e frontend.
 * Include potenza nominale, reale (con duty cycle) e configurazione priorità
 * per load shedding.
 */
@Getter
@Setter
@Builder
public class DeviceDto {

    private Long id;
    private String name;
    private String code;
    private String unit;
    private boolean active;

    private ApplianceType applianceType;

    private int nominalPowerW;
    private int standbyPowerW;
    private int currentPowerW;

    private Integer avgDailyUsageMinutes;

    private boolean concurrentAllowed;
    private int priority;

    /**
     * Lista nomi dispositivi disattivati automaticamente durante l'attivazione
     * di questo dispositivo per prevenire overload.
     */
    private java.util.List<String> sheddedDevices;
}