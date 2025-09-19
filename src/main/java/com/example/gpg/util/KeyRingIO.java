package com.example.gpg.util;

import org.bouncycastle.openpgp.PGPPublicKeyRing;
import org.bouncycastle.openpgp.PGPSecretKeyRing;
import org.bouncycastle.openpgp.PGPObjectFactory;
import org.bouncycastle.openpgp.operator.jcajce.JcaKeyFingerprintCalculator;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class KeyRingIO {

    private KeyRingIO() {}

    public static void saveSecretKeyRing(PGPSecretKeyRing secretKeyRing, Path path) throws IOException {
        createParent(path);
        Files.write(path, secretKeyRing.getEncoded());
    }

    public static void savePublicKeyRing(PGPPublicKeyRing publicKeyRing, Path path) throws IOException {
        createParent(path);
        Files.write(path, publicKeyRing.getEncoded());
    }

    public static PGPSecretKeyRing loadSecretKeyRing(Path path) throws IOException {
        byte[] data = Files.readAllBytes(path);
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            PGPObjectFactory factory = new PGPObjectFactory(in, new JcaKeyFingerprintCalculator());
            Object obj = factory.nextObject();
            if (obj instanceof PGPSecretKeyRing) {
                return (PGPSecretKeyRing) obj;
            }
            throw new IOException("File does not contain a PGPSecretKeyRing: " + path);
        }
    }

    public static PGPPublicKeyRing loadPublicKeyRing(Path path) throws IOException {
        byte[] data = Files.readAllBytes(path);
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            PGPObjectFactory factory = new PGPObjectFactory(in, new JcaKeyFingerprintCalculator());
            Object obj = factory.nextObject();
            if (obj instanceof PGPPublicKeyRing) {
                return (PGPPublicKeyRing) obj;
            }
            throw new IOException("File does not contain a PGPPublicKeyRing: " + path);
        }
    }

    private static void createParent(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
}


