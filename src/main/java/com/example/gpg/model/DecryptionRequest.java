package com.example.gpg.model;

import org.bouncycastle.openpgp.PGPSecretKeyRing;

/**
 * Request for decryption operation
 */
public class DecryptionRequest {
    private final byte[] encryptedData;
    private final PGPSecretKeyRing secretKeyRing;
    private final char[] password;

    public DecryptionRequest(byte[] encryptedData, PGPSecretKeyRing secretKeyRing, char[] password) {
        this.encryptedData = encryptedData.clone(); // Defensive copy
        this.secretKeyRing = secretKeyRing;
        this.password = password.clone(); // Defensive copy
    }

    public byte[] getEncryptedData() {
        return encryptedData.clone();
    }

    public PGPSecretKeyRing getSecretKeyRing() {
        return secretKeyRing;
    }

    /**
     * Get password (defensive copy)
     */
    public char[] getPassword() {
        return password.clone();
    }

    @Override
    public String toString() {
        return String.format("DecryptionRequest{dataSize=%d, hasSecretKeyRing=%s}",
            encryptedData.length, secretKeyRing != null);
    }
}
