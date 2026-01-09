package com.smart.sustainability.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entità JPA configurazione abitazione: potenza massima contrattuale,
 * fotovoltaico (coordinate, tilt, azimuth) e batteria.
 */
@Entity
@Table(name = "home_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder.Default
    private double maxPowerKw = 3.0;

    private boolean solarEnabled;
    private double solarPeakKw;

    private String addressCity;
    private String addressCountry;
    private String addressRegion;
    private String addressProvince;
    private String addressPostalCode;

    private Double solarLatitude;
    private Double solarLongitude;

    private double solarTiltDegrees;

    private double solarAzimuthDegrees;

    private boolean batteryEnabled;

    private double batteryCapacityKwh;

    private double batteryChargeLevelKwh;
}