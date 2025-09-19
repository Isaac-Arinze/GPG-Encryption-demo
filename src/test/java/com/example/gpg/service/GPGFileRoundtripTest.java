package com.example.gpg.service;

import com.example.gpg.config.GPGConfig;
import com.example.gpg.config.SecurityConfig;
import com.example.gpg.model.GPGKeyPair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class GPGFileRoundtripTest {

    @BeforeAll
    static void setupProvider() {
        SecurityConfig.initialize();
    }

    private Path tempDir;

    @AfterEach
    void cleanup() throws IOException {
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                .sorted((a, b) -> b.getNameCount() - a.getNameCount())
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
        }
    }

    @Test
    void fileEncryptDecrypt_roundtrip_ok() throws Exception {
        tempDir = Files.createTempDirectory("gpg-demo-" + UUID.randomUUID());
        Path input = tempDir.resolve("input.txt");
        Path encrypted = tempDir.resolve("input.txt.gpg");
        Path decrypted = tempDir.resolve("input.txt.dec");

        byte[] original = "File roundtrip test with GPG".getBytes();
        Files.write(input, original);

        GPGKeyService keyService = new GPGKeyService();
        GPGKeyPair keyPair = keyService.generateKeyPair(GPGConfig.DEMO_USER_ID, GPGConfig.DEMO_PASSWORD.toCharArray());

        GPGFileService fileService = new GPGFileService(new GPGEncryptionService(), new GPGDecryptionService());

        fileService.encryptFileTo(input.toFile(), encrypted.toFile(), keyService.getPublicKey(keyPair.secretKeyRing()));
        fileService.decryptFileTo(encrypted.toFile(), decrypted.toFile(), keyPair.secretKeyRing(), GPGConfig.DEMO_PASSWORD.toCharArray());

        byte[] roundtrip = Files.readAllBytes(decrypted);
        assertArrayEquals(original, roundtrip);
    }
}


