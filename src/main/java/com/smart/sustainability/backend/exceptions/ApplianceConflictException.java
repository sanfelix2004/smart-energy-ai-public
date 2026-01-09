package com.smart.sustainability.backend.exceptions;

/**
 * Lanciata quando si attiva un dispositivo incompatibile con altri già attivi.
 */
public class ApplianceConflictException extends ApiException {
    public ApplianceConflictException(String message) {
        super(message);
    }
}