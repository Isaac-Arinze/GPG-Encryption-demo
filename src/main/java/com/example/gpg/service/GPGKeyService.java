package com.example.gpg.service;

import com.example.gpg.config.GPGConfig;
import com.example.gpg.exception.KeyGenerationException;
import com.example.gpg.model.GPGKeyPair;
import org.bouncycastle.bcpg.HashAlgorithmTags;
import org.bouncycastle.bcpg.SymmetricKeyAlgorithmTags;
import org.bouncycastle.openpgp.*;
import org.bouncycastle.openpgp.operator.jcajce.*;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.RSAKeyGenParameterSpec;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Collections;

/**
 * Service for GPG key generation and management
 */
@Service
public class GPGKeyService {
    
    /**
     * Generate a new GPG key pair with default settings
     */
    public GPGKeyPair generateKeyPair(String userId, char[] password) throws KeyGenerationException {
        return generateKeyPair(userId, password, GPGConfig.DEFAULT_KEY_SIZE);
    }
    
    /**
     * Generate a new GPG key pair with specified key size
     */
    public GPGKeyPair generateKeyPair(String userId, char[] password, int keySize) throws KeyGenerationException {
        try {
            // Generate RSA key pair
            var keyGen = KeyPairGenerator.getInstance("RSA", GPGConfig.PROVIDER);
            keyGen.initialize(new RSAKeyGenParameterSpec(keySize, RSAKeyGenParameterSpec.F4));
            KeyPair keyPair = keyGen.generateKeyPair();
            
            // Create PGP key pair
            var currentTime = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC));
            var pgpKeyPair = new JcaPGPKeyPair(
                PGPPublicKey.RSA_GENERAL, keyPair, currentTime
            );
            
            // Create secret key ring
            var secretKeyRing = createSecretKeyRing(pgpKeyPair, userId, password);
            
            // Create public key ring  
            var publicKeyRing = createPublicKeyRing(pgpKeyPair, userId);
            
            return new GPGKeyPair(
                secretKeyRing,
                publicKeyRing,
                userId,
                LocalDateTime.now(),
                keySize
            );
            
        } catch (Exception e) {
            throw new KeyGenerationException("Failed to generate key pair for user: " + userId, e);
        }
    }
    
    /**
     * Create secret key ring from PGP key pair
     */
    private PGPSecretKeyRing createSecretKeyRing(org.bouncycastle.openpgp.PGPKeyPair keyPair, 
                                                String userId, char[] password) throws Exception {
        
        var sha1Calc = new JcaPGPDigestCalculatorProviderBuilder()
            .build()
            .get(HashAlgorithmTags.SHA1);
        
        var secretKey = new PGPSecretKey(
            PGPSignature.POSITIVE_CERTIFICATION,
            keyPair,
            userId,
            sha1Calc,
            null, // no subpackets
            null, // no unhashed subpackets
            new JcaPGPContentSignerBuilder(
                keyPair.getPublicKey().getAlgorithm(), 
                GPGConfig.HASH_ALGORITHM
            ).setProvider(GPGConfig.PROVIDER),
            new JcePBESecretKeyEncryptorBuilder(
                GPGConfig.SYMMETRIC_ALGORITHM, 
                sha1Calc
            ).setProvider(GPGConfig.PROVIDER).build(password)
        );
        
        return new PGPSecretKeyRing(Collections.singletonList(secretKey));
    }
    
    /**
     * Create public key ring from PGP key pair
     */
    private PGPPublicKeyRing createPublicKeyRing(org.bouncycastle.openpgp.PGPKeyPair keyPair, 
                                                String userId) throws Exception {
        
        return new PGPPublicKeyRing(Collections.singletonList(keyPair.getPublicKey()));
    }
    
    /**
     * Extract public key from secret key ring
     */
    public PGPPublicKey getPublicKey(PGPSecretKeyRing secretKeyRing) throws KeyGenerationException {
        try {
            var secretKey = secretKeyRing.getSecretKey();
            return secretKey.getPublicKey();
        } catch (Exception e) {
            throw new KeyGenerationException("Failed to extract public key", e);
        }
    }
    
    /**
     * Extract private key from secret key ring
     */
    public PGPPrivateKey getPrivateKey(PGPSecretKeyRing secretKeyRing, char[] password) 
            throws KeyGenerationException {
        try {
            var secretKey = secretKeyRing.getSecretKey();
            return secretKey.extractPrivateKey(
                new JcePBESecretKeyDecryptorBuilder()
                    .setProvider(GPGConfig.PROVIDER)
                    .build(password)
            );
        } catch (Exception e) {
            throw new KeyGenerationException("Failed to extract private key", e);
        }
    }
    
    /**
     * Validate key pair consistency
     */
    public boolean validateKeyPair(GPGKeyPair keyPair, char[] password) {
        try {
            var publicKey = getPublicKey(keyPair.secretKeyRing());
            var privateKey = getPrivateKey(keyPair.secretKeyRing(), password);
            
            return publicKey != null && 
                   privateKey != null && 
                   publicKey.getKeyID() == privateKey.getKeyID();
                   
        } catch (Exception e) {
            return false;
        }
    }
}
