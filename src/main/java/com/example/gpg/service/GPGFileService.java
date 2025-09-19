package com.example.gpg.service;

import com.example.gpg.config.GPGConfig;
import com.example.gpg.exception.DecryptionException;
import com.example.gpg.exception.EncryptionException;
import com.example.gpg.model.DecryptionRequest;
import org.bouncycastle.openpgp.PGPPublicKey;
import org.bouncycastle.openpgp.PGPSecretKeyRing;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * File helper for encrypting and decrypting files using the existing services.
 */
public class GPGFileService {

    private final GPGEncryptionService encryptionService;
    private final GPGDecryptionService decryptionService;

    public GPGFileService() {
        this.encryptionService = new GPGEncryptionService();
        this.decryptionService = new GPGDecryptionService();
    }

    public GPGFileService(GPGEncryptionService encryptionService, GPGDecryptionService decryptionService) {
        this.encryptionService = encryptionService;
        this.decryptionService = decryptionService;
    }

    /**
     * Encrypt an input file and write encrypted bytes to the output file.
     */
    public void encryptFileTo(File inputFile, File outputFile, PGPPublicKey publicKey)
            throws EncryptionException, IOException {
        var result = encryptionService.encryptFile(inputFile, publicKey);
        writeBytesAtomically(outputFile.toPath(), result.encryptedData());
    }

    /**
     * Decrypt an encrypted file and write the original bytes to the output file.
     */
    public void decryptFileTo(File inputEncryptedFile, File outputFile,
                              PGPSecretKeyRing secretKeyRing, char[] password)
            throws DecryptionException, IOException {
        var encrypted = Files.readAllBytes(inputEncryptedFile.toPath());
        var dec = decryptionService.decrypt(new DecryptionRequest(encrypted, secretKeyRing, password));
        writeBytesAtomically(outputFile.toPath(), dec.getOriginalData());
    }

    /**
     * Encrypt into managed directory defined by GPGConfig.ENCRYPTED_DIR.
     * Returns the path to the written encrypted file.
     */
    public Path encryptToManagedDirectory(Path inputFile, String outputFileName, PGPPublicKey publicKey)
            throws EncryptionException, IOException {
        String safeName = sanitizeFileName(Objects.requireNonNullElse(outputFileName, inputFile.getFileName().toString()))
                + GPGConfig.ENCRYPTED_EXT;
        Path outPath = resolveManagedPath(GPGConfig.ENCRYPTED_DIR, safeName);
        encryptFileTo(inputFile.toFile(), outPath.toFile(), publicKey);
        return outPath;
    }

    /**
     * Decrypt from managed encrypted directory into managed decrypted directory.
     * Returns the path to the written decrypted file.
     */
    public Path decryptFromManagedDirectory(String inputEncryptedName, String outputFileName,
                                            PGPSecretKeyRing secretKeyRing, char[] password)
            throws DecryptionException, IOException {
        String encSafe = sanitizeFileName(inputEncryptedName);
        String decSafe = sanitizeFileName(outputFileName);
        Path inPath = resolveManagedPath(GPGConfig.ENCRYPTED_DIR, encSafe);
        Path outPath = resolveManagedPath(GPGConfig.DECRYPTED_DIR, decSafe);
        decryptFileTo(inPath.toFile(), outPath.toFile(), secretKeyRing, password);
        return outPath;
    }

    private Path resolveManagedPath(String baseDir, String fileName) throws IOException {
        Path dir = Path.of(baseDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        return dir.resolve(fileName).normalize();
    }

    private String sanitizeFileName(String name) {
        if (name == null || name.isBlank()) {
            return "file";
        }
        String sanitized = name.replaceAll("[\\\\/\\r\\n\\t]", "_");
        if (sanitized.startsWith(".")) sanitized = sanitized.substring(1);
        return sanitized;
    }

    private void writeBytesAtomically(Path target, byte[] data) throws IOException {
        var parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tmp = Files.createTempFile(parent != null ? parent : Path.of("."), ".gpgtmp", null);
        try (var fos = new FileOutputStream(tmp.toFile())) {
            fos.write(data);
            fos.getFD().sync();
        }
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            // Fallback if filesystem doesn't support ATOMIC_MOVE
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}


