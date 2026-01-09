package com.smart.sustainability.backend.exceptions;

/**
 * Lanciata quando si verifica un errore nel calcolo stato energetico della
 * casa.
 */
public class EnergyStatusException extends RuntimeException {
    public EnergyStatusException(String msg) {
        super(msg);
    }
}
