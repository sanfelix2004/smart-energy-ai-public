package com.smart.sustainability.backend.exceptions;

/** Lanciata quando una risorsa richiesta non esiste nel database. */
public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(message);
    }
}
