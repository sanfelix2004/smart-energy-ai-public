package com.smart.sustainability.backend.exceptions;

/** Lanciata quando la potenza totale supera il limite contrattuale. */
public class PowerLimitExceededException extends ApiException {
    public PowerLimitExceededException(String message) {
        super(message);
    }
}