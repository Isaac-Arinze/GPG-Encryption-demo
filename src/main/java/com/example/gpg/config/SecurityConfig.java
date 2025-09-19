package com.example.gpg.config;

import jakarta.annotation.PostConstruct;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import java.security.Security;

/**
 * Security configuration and provider setup
 */
@Component
public final class SecurityConfig {

    private static boolean initialized = false;

    @PostConstruct
    public void postConstruct() {
        initialize();
    }

    /**
     * Initialize Bouncy Castle security provider
     */
    public static synchronized void initialize() {
        if (!initialized) {
            // Set system properties to allow unsigned Bouncy Castle provider
            System.setProperty("org.bouncycastle.bc.unsupported.jce", "true");
            System.setProperty("org.bouncycastle.allow_jce", "true");

            if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
                Security.addProvider(new BouncyCastleProvider());
            }
            initialized = true;
        }
    }

    /**
     * Check if Bouncy Castle provider is available
     */
    public static boolean isBouncyCastleAvailable() {
        return Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) != null;
    }

    /**
     * Get provider name
     */
    public static String getProviderName() {
        return BouncyCastleProvider.PROVIDER_NAME;
    }
}
