package com.smart.sustainability.backend.exceptions;

/** Lanciata quando si supera il limite di dispositivi contemporanei attivi. */
public class ConcurrentDevicesLimitException extends ApiException {
    public ConcurrentDevicesLimitException(String message) {
        super(message);
    }
}