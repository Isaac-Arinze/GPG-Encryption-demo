package com.example.gpg.controller;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gpg.config.GPGConfig;
import com.example.gpg.model.DecryptionRequest;
import com.example.gpg.model.EncryptionResult;
import com.example.gpg.model.GPGKeyPair;
import com.example.gpg.service.GPGDecryptionService;
import com.example.gpg.service.GPGEncryptionService;
import com.example.gpg.service.GPGKeyService;

@RestController
@RequestMapping("/api/gpg")
public class GPGController {

    private final GPGKeyService keyService;
    private final GPGEncryptionService encryptionService;
    private final GPGDecryptionService decryptionService;

    public GPGController(GPGKeyService keyService,
                         GPGEncryptionService encryptionService,
                         GPGDecryptionService decryptionService) {
        this.keyService = keyService;
        this.encryptionService = encryptionService;
        this.decryptionService = decryptionService;
    }

    @PostMapping("/demo")
    public ResponseEntity<?> demo(@RequestBody(required = false) Map<String, String> payload) throws Exception {
        String message = payload != null ?
            payload.getOrDefault("message", "Hello from Spring Boot GPG demo!") :
            "Hello from Spring Boot GPG demo!";

        GPGKeyPair keyPair = keyService.generateKeyPair(
            GPGConfig.DEMO_USER_ID,
            GPGConfig.DEMO_PASSWORD.toCharArray()
        );

        var publicKey = keyService.getPublicKey(keyPair.secretKeyRing());
        EncryptionResult enc = encryptionService.encrypt(message, publicKey);

        var dec = decryptionService.decrypt(new DecryptionRequest(
            enc.encryptedData(), keyPair.secretKeyRing(), GPGConfig.DEMO_PASSWORD.toCharArray()
        ));

        String decrypted = new String(dec.getOriginalData(), StandardCharsets.UTF_8);

        return ResponseEntity.ok(Map.of(
            "original", message,
            "decrypted", decrypted,
            "ok", message.equals(decrypted),
            "keyId", String.format("%016X", enc.recipientKeyId())
        ));
    }
}
