package com.smart.sustainability.backend.exceptions;

/** Lanciata quando il processamento AI Gemini fallisce o restituisce errore. */
public class AIProcessingException extends RuntimeException {
    public AIProcessingException(String msg) {
        super(msg);
    }
}
