package com.smart.sustainability.backend.exceptions;

/** Lanciata quando la richiesta contiene dati non validi o mancanti. */
public class BadRequestException extends ApiException {
    public BadRequestException(String message) {
        super(message);
    }
}
