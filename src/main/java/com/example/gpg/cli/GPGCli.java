package com.example.gpg.cli;

import com.example.gpg.config.SecurityConfig;
import com.example.gpg.service.GPGEncryptionService;
import com.example.gpg.service.GPGDecryptionService;
import com.example.gpg.service.GPGFileService;
import com.example.gpg.util.KeyRingIO;
import org.bouncycastle.openpgp.PGPPublicKey;
import org.bouncycastle.openpgp.PGPSecretKeyRing;

import java.nio.file.Path;

public final class GPGCli {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            printUsageAndExit();
        }
        SecurityConfig.initialize();

        switch (args[0]) {
            case "gen":
                // gen <publicKeyRingFile> <secretKeyRingFile>
                if (args.length != 3) printUsageAndExit();
                var keyService = new com.example.gpg.service.GPGKeyService();
                var keyPair = keyService.generateKeyPair("cli@example.com", "pass".toCharArray());
                KeyRingIO.savePublicKeyRing(keyPair.publicKeyRing(), Path.of(args[1]));
                KeyRingIO.saveSecretKeyRing(keyPair.secretKeyRing(), Path.of(args[2]));
                System.out.println("Generated keypair: " + keyPair.getKeyIdHex());
                break;
            case "enc":
                // enc <inputFile> <outputFile> <publicKeyRingFile>
                if (args.length != 4) printUsageAndExit();
                PGPPublicKey pub = KeyRingIO.loadPublicKeyRing(Path.of(args[3])).getPublicKey();
                new GPGFileService(new GPGEncryptionService(), new GPGDecryptionService())
                        .encryptFileTo(Path.of(args[1]).toFile(), Path.of(args[2]).toFile(), pub);
                System.out.println("Encrypted -> " + args[2]);
                break;
            case "dec":
                // dec <inputEncryptedFile> <outputFile> <secretKeyRingFile> <password>
                if (args.length != 5) printUsageAndExit();
                PGPSecretKeyRing sec = KeyRingIO.loadSecretKeyRing(Path.of(args[3]));
                new GPGFileService(new GPGEncryptionService(), new GPGDecryptionService())
                        .decryptFileTo(Path.of(args[1]).toFile(), Path.of(args[2]).toFile(), sec, args[4].toCharArray());
                System.out.println("Decrypted -> " + args[2]);
                break;
            default:
                printUsageAndExit();
        }
    }

    private static void printUsageAndExit() {
        System.err.println("Usage:");
        System.err.println("  gen <publicKeyRingFile> <secretKeyRingFile>");
        System.err.println("  enc <inputFile> <outputFile> <publicKeyRingFile>");
        System.err.println("  dec <inputEncryptedFile> <outputFile> <secretKeyRingFile> <password>");
        System.exit(1);
    }
}


