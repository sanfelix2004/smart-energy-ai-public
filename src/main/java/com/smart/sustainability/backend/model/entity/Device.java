package com.smart.sustainability.backend.model.entity;

import com.smart.sustainability.backend.model.enums.ApplianceType;
import com.smart.sustainability.backend.utils.Constants;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entità JPA dispositivo elettrico con calcolo dinamico potenza reale basato su
 * duty cycle e stato ON/OFF.
 * Include logica priorità per load shedding: dispositivi priorità 1 (critici)
 * non vengono mai distaccati.
 */
@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String code;

    private String unit;

    private boolean active;

    @Enumerated(EnumType.STRING)
    private ApplianceType applianceType;

    private int nominalPowerW;

    private int standbyPowerW;

    private int currentPowerW;

    @Builder.Default
    private int priority = Constants.DEFAULT_PRIORITY;

    private boolean concurrentAllowed = true;

    private Integer avgDailyUsageMinutes;

    private java.time.LocalDateTime lastSwitchedOn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User owner;

    public void updateCurrentPower() {
        if (active) {
            double dutyCycle = (applianceType != null)
                    ? applianceType.getDutyCycle()
                    : 0.70;

            this.currentPowerW = (int) Math.round(nominalPowerW * dutyCycle + standbyPowerW);
        } else {
            this.currentPowerW = standbyPowerW;
        }
    }

    public void assignPowerFromType() {
        if (applianceType != null) {
            this.nominalPowerW = applianceType.getNominalPowerW();
            this.standbyPowerW = applianceType.getStandbyPowerW();
        }
    }
}