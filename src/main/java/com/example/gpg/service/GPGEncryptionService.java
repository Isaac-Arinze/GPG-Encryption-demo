package com.example.gpg.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Date;

import org.bouncycastle.openpgp.PGPCompressedDataGenerator;
import org.bouncycastle.openpgp.PGPEncryptedDataGenerator;
import org.bouncycastle.openpgp.PGPLiteralData;
import org.bouncycastle.openpgp.PGPLiteralDataGenerator;
import org.bouncycastle.openpgp.PGPPublicKey;
import org.bouncycastle.openpgp.operator.jcajce.JcePGPDataEncryptorBuilder;
import org.bouncycastle.openpgp.operator.jcajce.JcePublicKeyKeyEncryptionMethodGenerator;
import org.springframework.stereotype.Service;

import com.example.gpg.config.GPGConfig;
import com.example.gpg.exception.EncryptionException;
import com.example.gpg.model.EncryptionResult;

/**
 * Service for GPG encryption operations
 */
@Service
public class GPGEncryptionService {
    
    private final SecureRandom secureRandom;
    
    public GPGEncryptionService() {
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Encrypt string data using public key
     */
    public EncryptionResult encrypt(String data, PGPPublicKey publicKey) throws EncryptionException {
        var dataBytes = data.getBytes(StandardCharsets.UTF_8);
        var encryptedBytes = encrypt(dataBytes, publicKey);
        
        return new EncryptionResult(
            encryptedBytes,
            publicKey.getKeyID(),
            LocalDateTime.now(),
            dataBytes.length,
            encryptedBytes.length,
            getAlgorithmName()
        );
    }
    
    /**
     * Encrypt byte array using public key
     */
    public byte[] encrypt(byte[] data, PGPPublicKey publicKey) throws EncryptionException {
        try {
            return performEncryption(data, publicKey);
        } catch (Exception e) {
            throw new EncryptionException(
                "Failed to encrypt data", 
                publicKey.getKeyID(), 
                e
            );
        }
    }
    
    /**
     * Encrypt file using public key
     */
    public EncryptionResult encryptFile(File inputFile, PGPPublicKey publicKey) throws EncryptionException {
        try {
            var data = readFileBytes(inputFile);
            var encryptedData = encrypt(data, publicKey);
            
            return new EncryptionResult(
                encryptedData,
                publicKey.getKeyID(),
                LocalDateTime.now(),
                data.length,
                encryptedData.length,
                getAlgorithmName()
            );
            
        } catch (IOException e) {
            throw new EncryptionException(
                "Failed to read input file: " + inputFile.getName(), 
                publicKey.getKeyID(), 
                e
            );
        }
    }
    
    /**
     * Core encryption logic
     */
    private byte[] performEncryption(byte[] data, PGPPublicKey publicKey) throws Exception {
        ByteArrayOutputStream encOut = new ByteArrayOutputStream();
        PGPEncryptedDataGenerator encGen = new PGPEncryptedDataGenerator(
            new JcePGPDataEncryptorBuilder(GPGConfig.SYMMETRIC_ALGORITHM)
                .setWithIntegrityPacket(GPGConfig.WITH_INTEGRITY_PACKET)
                .setSecureRandom(secureRandom)
                .setProvider(GPGConfig.PROVIDER)
        );
        encGen.addMethod(new JcePublicKeyKeyEncryptionMethodGenerator(publicKey).setProvider(GPGConfig.PROVIDER));

        OutputStream cOut = encGen.open(encOut, new byte[4096]);
        PGPCompressedDataGenerator compGen = new PGPCompressedDataGenerator(GPGConfig.COMPRESSION_ALGORITHM);
        OutputStream compOut = compGen.open(cOut);
        
        PGPLiteralDataGenerator lData = new PGPLiteralDataGenerator();
        OutputStream lOut = lData.open(
            compOut,
            PGPLiteralData.BINARY,
            "",
            data.length,
            new Date()
        );
        
        lOut.write(data);

        lOut.close();
        compOut.close();
        cOut.close();
        encGen.close();

        return encOut.toByteArray();
    }
    
    /**
     * Write compressed literal data
     */
    private void writeCompressedData(OutputStream out, byte[] data) throws Exception {
        var compGen = new PGPCompressedDataGenerator(GPGConfig.COMPRESSION_ALGORITHM);
        try (var compOut = compGen.open(out)) {
            writeLiteralData(compOut, data);
        }
    }
    
    /**
     * Write literal data
     */
    private void writeLiteralData(OutputStream out, byte[] data) throws Exception {
        var lData = new PGPLiteralDataGenerator();
        
        try (var lOut = lData.open(
                out, 
                PGPLiteralData.BINARY, 
                "", // no filename
                data.length, 
                new Date()
             )) {
            lOut.write(data);
        }
    }
    
    /**
     * Read file into byte array
     */
    private byte[] readFileBytes(File file) throws IOException {
        try (var fis = new FileInputStream(file);
             var baos = new ByteArrayOutputStream()) {
            
            var buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }
    
    /**
     * Get algorithm description
     */
    private String getAlgorithmName() {
        return switch (GPGConfig.SYMMETRIC_ALGORITHM) {
            case 7 -> "AES-128";
            case 8 -> "AES-192"; 
            case 9 -> "AES-256";
            default -> "Unknown";
        };
    }
    
    /**
     * Validate public key for encryption
     */
    public boolean isValidForEncryption(PGPPublicKey publicKey) {
        return publicKey != null && 
               !publicKey.isRevoked() && 
               publicKey.isEncryptionKey();
    }
    
    /**
     * Get key information string
     */
    public String getKeyInfo(PGPPublicKey publicKey) {
        return String.format(
            "Key ID: %016X, Algorithm: %s, Bits: %d, Created: %s",
            publicKey.getKeyID(),
            publicKey.getAlgorithm() == PGPPublicKey.RSA_GENERAL ? "RSA" : "Unknown",
            publicKey.getBitStrength(),
            publicKey.getCreationTime()
        );
    }
}
