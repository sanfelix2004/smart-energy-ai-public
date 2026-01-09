package com.smart.sustainability.backend.exceptions;

/** Lanciata quando l'utente non è autenticato o il token è invalido. */
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
