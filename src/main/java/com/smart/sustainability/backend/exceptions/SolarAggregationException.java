package com.smart.sustainability.backend.exceptions;

/**
 * Lanciata quando si verifica un errore nell'aggregazione dati solari per
 * grafici.
 */
public class SolarAggregationException extends ApiException {

    public SolarAggregationException(String message) {
        super(message);
    }
}
