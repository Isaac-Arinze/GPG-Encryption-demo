package com.example.gpg.config;

import org.bouncycastle.bcpg.CompressionAlgorithmTags;
import org.bouncycastle.bcpg.HashAlgorithmTags;
import org.bouncycastle.bcpg.SymmetricKeyAlgorithmTags;

/**
 * Configuration constants for GPG operations
 */
public final class GPGConfig {
    
    // Key generation settings
    public static final int DEFAULT_KEY_SIZE = 2048;
    public static final int STRONG_KEY_SIZE = 4096;
    
    // Encryption algorithms
    public static final int SYMMETRIC_ALGORITHM = SymmetricKeyAlgorithmTags.AES_256;
    public static final int HASH_ALGORITHM = HashAlgorithmTags.SHA256;
    public static final int COMPRESSION_ALGORITHM = CompressionAlgorithmTags.ZIP;
    
    // File settings
    public static final String PUBLIC_KEY_DIR = "keys/public/";
    public static final String PRIVATE_KEY_DIR = "keys/private/";
    public static final String ENCRYPTED_DIR = "encrypted/";
    public static final String DECRYPTED_DIR = "decrypted/";
    
    // File extensions
    public static final String PUBLIC_KEY_EXT = ".pub";
    public static final String PRIVATE_KEY_EXT = ".key";
    public static final String ENCRYPTED_EXT = ".gpg";
    
    // Security settings
    public static final boolean WITH_INTEGRITY_PACKET = true;
    public static final String PROVIDER = "BC";
    
    // Demo settings
    public static final String DEMO_USER_ID = "demo@example.com";
    public static final String DEMO_PASSWORD = "securePassword123";
    
    // Prevent instantiation
    private GPGConfig() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}
