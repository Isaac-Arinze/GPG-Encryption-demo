package com.example.gpg.exception;

/**
 * Exception for key generation errors
 */
public class KeyGenerationException extends GPGException {
    
    public KeyGenerationException(String message) {
        super("Key generation failed: " + message);
    }
    
    public KeyGenerationException(String message, Throwable cause) {
        super("Key generation failed: " + message, cause);
    }
    
    public KeyGenerationException(Throwable cause) {
        super("Key generation failed", cause);
    }
}


