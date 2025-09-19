package com.example.gpg.model;

import java.time.LocalDateTime;

/**
 * Result of encryption operation
 */
public record EncryptionResult(
    byte[] encryptedData,
    long recipientKeyId,
    LocalDateTime encryptedAt,
    int originalSize,
    int encryptedSize,
    String algorithm
) {

    public double getCompressionRatio() {
        return originalSize > 0 ? (double) encryptedSize / originalSize : 0.0;
    }

    @Override
    public String toString() {
        return String.format("EncryptionResult{keyId='%016X', originalSize=%d, encryptedSize=%d, ratio=%.2f, algorithm='%s'}",
            recipientKeyId, originalSize, encryptedSize, getCompressionRatio(), algorithm);
    }
}
