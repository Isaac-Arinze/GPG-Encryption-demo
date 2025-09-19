package com.example.gpg.model;

import org.bouncycastle.openpgp.PGPPublicKeyRing;
import org.bouncycastle.openpgp.PGPSecretKeyRing;
import java.time.LocalDateTime;

/**
 * Wrapper for GPG key pair with metadata
 */
public record GPGKeyPair(
    PGPSecretKeyRing secretKeyRing,
    PGPPublicKeyRing publicKeyRing,
    String userId,
    LocalDateTime createdAt,
    int keySize
) {

    public long getKeyId() {
        return publicKeyRing.getPublicKey().getKeyID();
    }

    public String getKeyIdHex() {
        return String.format("%016X", getKeyId());
    }

    @Override
    public String toString() {
        return String.format("GPGKeyPair{userId='%s', keyId='%s', keySize=%d, createdAt=%s}",
            userId, getKeyIdHex(), keySize, createdAt);
    }
}
