package com.smart.sustainability.backend.exceptions;

/**
 * Lanciata quando si verifica un errore nella gestione produzione energia
 * 
 * solare.
 */
public class SolarEnergyException extends RuntimeException {

    public SolarEnergyException(String message) {
        super(message);
    }
}
