package com.example.gpg.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.bouncycastle.openpgp.PGPCompressedData;
import org.bouncycastle.openpgp.PGPEncryptedDataList;
import org.bouncycastle.openpgp.PGPLiteralData;
import org.bouncycastle.openpgp.PGPObjectFactory;
import org.bouncycastle.openpgp.PGPPrivateKey;
import org.bouncycastle.openpgp.PGPPublicKeyEncryptedData;
import org.bouncycastle.openpgp.PGPSecretKeyRing;
import org.bouncycastle.openpgp.PGPUtil;
import org.bouncycastle.openpgp.operator.jcajce.JcaKeyFingerprintCalculator;
import org.bouncycastle.openpgp.operator.jcajce.JcaPGPDigestCalculatorProviderBuilder;
import org.bouncycastle.openpgp.operator.jcajce.JcePBESecretKeyDecryptorBuilder;
import org.bouncycastle.openpgp.operator.jcajce.JcePublicKeyDataDecryptorFactoryBuilder;
import org.springframework.stereotype.Service;

import com.example.gpg.config.GPGConfig;
import com.example.gpg.exception.DecryptionException;
import com.example.gpg.model.DecryptionRequest;

/**
 * Service for GPG decryption operations
 */
@Service
public class GPGDecryptionService {

    /**
     * Decrypt data using secret key and return result with validation
     */
    public DecryptionResult decrypt(DecryptionRequest request) throws DecryptionException {
        try {
            return performDecryption(request);
        } catch (Exception e) {
            throw new DecryptionException("Failed to decrypt data", null, e);
        }
    }

    /**
     * Core decryption logic
     */
    private DecryptionResult performDecryption(DecryptionRequest request) throws Exception {
        var encryptedData = request.getEncryptedData();
        var secretKeyRing = request.getSecretKeyRing();
        var password = request.getPassword();

        // Create decryption data parser
        try (var inputStream = new ByteArrayInputStream(encryptedData)) {
            var pgpF = PGPUtil.getDecoderStream(inputStream);
            var enc = new PGPObjectFactory(pgpF, new JcaKeyFingerprintCalculator()).nextObject();

            if (!(enc instanceof PGPEncryptedDataList)) {
                throw new IllegalArgumentException("Encrypted message does not contain PGP encrypted data");
            }

            var encList = (PGPEncryptedDataList) enc;
            PGPPrivateKey privateKey = null;
            PGPPublicKeyEncryptedData publicKeyEncryptedData = null;

            // Find encrypted data for our key
            for (var it = encList.getEncryptedDataObjects(); it.hasNext(); ) {
                var pgpEnc = it.next();

                if (pgpEnc instanceof PGPPublicKeyEncryptedData) {
                    var pk = (PGPPublicKeyEncryptedData) pgpEnc;
                    privateKey = getPrivateKey(secretKeyRing, pk.getKeyID(), password);

                    if (privateKey != null) {
                        publicKeyEncryptedData = pk;
                        break;
                    }
                }
            }

            if (privateKey == null) {
                throw new DecryptionException("No decryption key found", null, null);
            }

            // Decrypt the data
            try (var clear = publicKeyEncryptedData.getDataStream(new JcePublicKeyDataDecryptorFactoryBuilder()
                    .setProvider(GPGConfig.PROVIDER).build(privateKey))) {

                var objectFactory = new PGPObjectFactory(clear, new JcaKeyFingerprintCalculator());
                Object message = objectFactory.nextObject();

                InputStream dataStream = clear;

                // Handle compressed data
                if (message instanceof PGPCompressedData) {
                    var compressedData = (PGPCompressedData) message;
                    dataStream = compressedData.getDataStream();
                    var tempObjectFactory = new PGPObjectFactory(dataStream, new JcaKeyFingerprintCalculator());
                    message = tempObjectFactory.nextObject();
                }

                // Handle literal data
                if (message instanceof PGPLiteralData) {
                    var literalData = (PGPLiteralData) message;
                    try (var literalStream = literalData.getDataStream();
                         var bytesOut = new ByteArrayOutputStream()) {

                        pipeStream(literalStream, bytesOut);

                        // IMPORTANT: Verify the integrity of the decrypted data.
                        // This consumes the rest of the stream and checks the integrity packet.
                        if (publicKeyEncryptedData.verify()) {
                            return new DecryptionResult(bytesOut.toByteArray(), System.nanoTime());
                        } else {
                            throw new DecryptionException("Integrity check failed", null, null);
                        }
                    }
                }

                throw new DecryptionException("Error: Unexpected message type. Expected PGPLiteralData.", null, null);
            }
        }
    }

    /**
     * Extract private key from secret key ring
     */
    private PGPPrivateKey getPrivateKey(PGPSecretKeyRing secretKeyRing, long keyId, char[] password)
            throws Exception {

        var secretKey = secretKeyRing.getSecretKey(keyId);
        if (secretKey == null) {
            return null;
        }

        return secretKey.extractPrivateKey(new JcePBESecretKeyDecryptorBuilder(
            new JcaPGPDigestCalculatorProviderBuilder().setProvider(GPGConfig.PROVIDER).build())
            .setProvider(GPGConfig.PROVIDER).build(password));
    }

    /**
     * Reads all bytes from an input stream and writes them to an output stream.
     * Uses a manual buffering approach to avoid stream closure issues.
     */
    private void pipeStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        int bytesRead;
        try {
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            // Handle potential EOF issues gracefully
            if (!"Unexpected end of ZLIB input stream".equals(e.getMessage()) &&
                !"EOF before compression end".equals(e.getMessage())) {
                throw e;
            }
        }
        out.flush();
    }

    /**
     * Result class for decryption operation
     */
    public static class DecryptionResult {
        private final byte[] originalData;
        private final long decryptedAt;

        public DecryptionResult(byte[] originalData, long decryptedAt) {
            this.originalData = originalData.clone();
            this.decryptedAt = decryptedAt;
        }

        public byte[] getOriginalData() {
            return originalData.clone();
        }

        public long getDecryptedAt() {
            return decryptedAt;
        }

        public int getDataSize() {
            return originalData.length;
        }
    }
}
