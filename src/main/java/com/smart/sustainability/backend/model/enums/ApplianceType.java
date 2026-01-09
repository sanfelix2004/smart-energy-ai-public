package com.smart.sustainability.backend.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ApplianceType {

    // === CONSERVAZIONE FREDDO (ciclo compressore) ===
    FRIDGE("Frigorifero", 150, 10, 1440, 0.35, -1), // Sempre acceso
    FREEZER("Congelatore", 180, 10, 1440, 0.40, -1), // Sempre acceso

    // === CUCINA (uso diretto 100%) ===
    OVEN("Forno elettrico", 2200, 5, 60, 1.0, 180), // Max 3 ore
    MICROWAVE("Microonde", 1200, 3, 10, 1.0, 30), // Max 30 min
    DISHWASHER("Lavastoviglie", 1800, 5, 90, 0.85, 180), // Max 3 ore
    COOKTOP_ELECTRIC("Piano cottura elettrico", 2000, 5, 45, 0.70, 120), // Max 2 ore
    COOKTOP_INDUCTION("Piano induzione", 3000, 5, 45, 0.70, 120), // Max 2 ore
    KETTLE("Bollitore elettrico", 1800, 0, 5, 1.0, 20), // Max 20 min
    COFFEE_MACHINE("Macchina del caffè", 1000, 3, 15, 0.60, 60), // Max 1h
    HOOD("Cappa aspirante", 150, 3, 30, 0.80, 120), // Max 2 ore

    // === LAVANDERIA ===
    WASHING_MACHINE("Lavatrice", 1800, 3, 60, 0.70, 180), // Max 3 ore
    DRYER("Asciugatrice", 2500, 3, 60, 0.90, 180), // Max 3 ore
    WASHER_DRYER("Lavasciuga", 2500, 3, 90, 0.75, 300), // Max 5 ore
    IRON("Ferro da stiro", 1800, 0, 20, 0.60, 60), // Max 1 ora (Sicurezza)

    // === CLIMATIZZAZIONE (termoregolazione) ===
    AIR_CONDITIONER_SMALL("Climatizzatore piccolo", 800, 5, 240, 0.50, -1),
    AIR_CONDITIONER_MEDIUM("Climatizzatore medio", 1500, 5, 300, 0.55, -1),
    AIR_CONDITIONER_LARGE("Climatizzatore grande", 2500, 5, 360, 0.60, -1),
    HEAT_PUMP("Pompa di calore", 3000, 5, 480, 0.55, -1),
    ELECTRIC_HEATER_SMALL("Stufetta piccola", 800, 0, 120, 0.75, 240), // Max 4 ore
    ELECTRIC_HEATER_LARGE("Stufetta grande", 2000, 0, 180, 0.80, 240), // Max 4 ore
    DEHUMIDIFIER("Deumidificatore", 400, 3, 360, 0.65, -1),
    FAN("Ventilatore", 60, 1, 300, 1.0, 720), // Max 12 ore

    // === ILLUMINAZIONE (sempre ON quando attivo) ===
    LIGHT_LED("Illuminazione LED", 10, 0, 240, 1.0, -1),
    LIGHT_HALOGEN("Illuminazione alogena", 50, 0, 240, 1.0, -1),

    // === INTRATTENIMENTO ===
    TV_SMALL("TV piccola", 60, 5, 180, 1.0, 360), // Max 6 ore
    TV_LARGE("TV grande", 120, 8, 240, 1.0, 360), // Max 6 ore
    CONSOLE("Console (PS/Xbox)", 200, 5, 120, 0.85, 360), // Max 6 ore
    PC_DESKTOP("PC fisso", 250, 5, 240, 0.70, -1),
    LAPTOP("Laptop", 80, 3, 360, 0.60, -1),
    MONITOR("Monitor PC", 40, 3, 480, 1.0, -1),
    ROUTER("Router/Modem", 15, 10, 1440, 1.0, -1),
    SOUND_SYSTEM("Impianto audio", 120, 5, 60, 0.80, 360), // Max 6 ore

    // === PULIZIA ===
    VACUUM("Aspirapolvere", 900, 0, 20, 1.0, 60), // Max 1 ora
    ROBOT_VACUUM("Robot aspirapolvere", 50, 3, 60, 0.90, 120), // Max 2 ore
    HAIR_DRYER("Asciugacapelli", 1600, 0, 10, 1.0, 30), // Max 30 min

    // === ACQUA CALDA (termoregolazione) ===
    WATER_HEATER_ELECTRIC("Scaldabagno elettrico", 2000, 5, 180, 0.40, -1),
    WATER_HEATER_HEATPUMP("Scaldabagno pompa di calore", 800, 5, 180, 0.50, -1),

    // === JOLLY ===
    CUSTOM("Altro / Personalizzato", 1000, 0, 60, 0.70, -1); // Default disabilitato

    private final String displayName;
    private final int nominalPowerW;
    private final int standbyPowerW;

    /**
     * Durata d'uso giornaliera media stimata (minuti).
     */
    private final int avgDailyUsageMinutes;

    /**
     * Duty Cycle: frazione di tempo con carico reale (0.0 = mai pieno carico, 1.0 =
     * sempre pieno carico).
     * Usato per calcolare energia reale: energy = power * time * dutyCycle.
     */
    private final double dutyCycle;

    /**
     * Limite di sicurezza (in minuti). Se metti < 0 allora è disattivato.
     * Se un dispositivo rimane acceso di fila per più di questo tempo,
     * il sistema lo spegne in automatico.
     */
    private final int safetyCutoffMinutes;
}