// GPGException.java
package com.example.gpg.exception;

/**
 * Base exception for GPG operations
 */
public class GPGException extends Exception {
    
    public GPGException(String message) {
        super(message);
    }
    
    public GPGException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public GPGException(Throwable cause) {
        super(cause);
    }
}