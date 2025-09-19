package com.example.gpg.exception;

/**
 * Exception for decryption errors
 */
public class DecryptionException extends GPGException {
    
    private final Long keyId;
    
    public DecryptionException(String message) {
        this(message, null, null);
    }
    
    public DecryptionException(String message, Long keyId) {
        this(message, keyId, null);
    }
    
    public DecryptionException(String message, Long keyId, Throwable cause) {
        super(formatMessage(message, keyId), cause);
        this.keyId = keyId;
    }
    
    public Long getKeyId() {
        return keyId;
    }
    
    private static String formatMessage(String message, Long keyId) {
        return keyId != null 
            ? String.format("Decryption failed for key %016X: %s", keyId, message)
            : "Decryption failed: " + message;
    }
}


