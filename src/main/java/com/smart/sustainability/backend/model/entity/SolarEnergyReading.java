package com.smart.sustainability.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entità JPA lettura produzione fotovoltaica: timestamp, potenza (kW), energia
 * (kWh) e flag simulazione.
 */
@Entity
@Table(name = "solar_energy_readings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolarEnergyReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private double powerKw;

    @Column(nullable = false)
    private double energyKwh;

    @Column(nullable = false)
    @Builder.Default
    private boolean simulated = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
