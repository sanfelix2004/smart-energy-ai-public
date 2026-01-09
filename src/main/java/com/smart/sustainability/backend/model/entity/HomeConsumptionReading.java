package com.smart.sustainability.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entità JPA lettura consumo domestico: timestamp, potenza istantanea (kW) ed
 * energia intervallo (kWh).
 */
@Entity
@Table(name = "home_consumption_readings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeConsumptionReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private double powerKw;

    @Column(nullable = false)
    private double energyKwh;
}
