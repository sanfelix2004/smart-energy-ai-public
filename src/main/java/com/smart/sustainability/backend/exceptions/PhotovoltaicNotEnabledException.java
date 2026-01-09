package com.smart.sustainability.backend.exceptions;

/**
 * Lanciata quando si tenta di accedere a funzioni fotovoltaico con modulo
 * disabilitato nelle impostazioni.
 */
public class PhotovoltaicNotEnabledException extends RuntimeException {
    public PhotovoltaicNotEnabledException(String message) {
        super(message);
    }
}
