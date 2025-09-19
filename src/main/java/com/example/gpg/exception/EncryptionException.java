package com.example.gpg.exception;

/**
 * Exception for encryption errors
 */
public class EncryptionException extends GPGException {
    
    private final Long keyId;
    
    public EncryptionException(String message) {
        this(message, null, null);
    }
    
    public EncryptionException(String message, Long keyId) {
        this(message, keyId, null);
    }
    
    public EncryptionException(String message, Long keyId, Throwable cause) {
        super(formatMessage(message, keyId), cause);
        this.keyId = keyId;
    }
    
    public Long getKeyId() {
        return keyId;
    }
    
    private static String formatMessage(String message, Long keyId) {
        return keyId != null 
            ? String.format("Encryption failed for key %016X: %s", keyId, message)
            : "Encryption failed: " + message;
    }
}


