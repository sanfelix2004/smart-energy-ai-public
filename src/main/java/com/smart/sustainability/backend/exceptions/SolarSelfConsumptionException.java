package com.smart.sustainability.backend.exceptions;

/**
 * Lanciata quando si verifica un errore nel calcolo bilancio autoconsumo
 * fotovoltaico.
 */
public class SolarSelfConsumptionException extends RuntimeException {
    public SolarSelfConsumptionException(String message) {
        super(message);
    }
}
