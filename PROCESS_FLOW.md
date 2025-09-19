# GPG Encryption Demo - Process Flow

This document outlines the process flow of the GPG Encryption Demo application. The application demonstrates GPG (GNU Privacy Guard) encryption and decryption through both a web-based API and a command-line interface (CLI).

## 1. Application Startup

The application is a standard Spring Boot application. The entry point is the `GPGApplication.java` class.

- **`GPGApplication.main()`**:
  - Initializes the Bouncy Castle security provider via `SecurityConfig.initialize()`.
  - Starts the Spring Boot application using `SpringApplication.run()`.

## 2. Web API Flow (`/api/gpg`)

The application exposes a RESTful API for GPG operations, handled by the `GPGController`.

- **Endpoint**: `POST /api/gpg/demo`
- **Controller**: `GPGController.java`

### 2.1. Demo Endpoint (`/api/gpg/demo`)

This endpoint provides a quick demonstration of the entire encryption/decryption cycle.

1.  **Request**: A JSON payload with an optional `message` field. If no message is provided, a default message is used.
2.  **Key Generation**:
    - A new GPG key pair (public and secret keys) is generated using the `GPGKeyService`.
    - The key pair is generated for a demo user ID (`demo@example.com`) with a hardcoded password.
3.  **Encryption**:
    - The `GPGEncryptionService` is used to encrypt the message.
    - The public key from the newly generated key pair is used for encryption.
    - The service uses Bouncy Castle for PGP encryption, including data compression.
4.  **Decryption**:
    - The `GPGDecryptionService` is used to decrypt the encrypted message.
    - It uses the secret key from the generated key pair and the password to perform the decryption.
5.  **Response**: The endpoint returns a JSON object containing:
    - The original message.
    - The decrypted message.
    - A boolean flag (`ok`) indicating if the original and decrypted messages match.
    - The Key ID of the recipient's key.

## 3. Command-Line Interface (CLI) Flow

The `GPGCli.java` class provides a command-line interface for GPG operations. This is useful for scripting and manual file operations.

The CLI supports three main commands: `gen`, `enc`, and `dec`.

### 3.1. Key Generation (`gen`)

- **Usage**: `java -jar gpg-cli.jar gen <publicKeyRingFile> <secretKeyRingFile>`
- **Functionality**:
  - Generates a new GPG key pair.
  - Saves the public key ring to the specified `<publicKeyRingFile>`.
  - Saves the secret key ring to the specified `<secretKeyRingFile>`.

### 3.2. Encryption (`enc`)

- **Usage**: `java -jar gpg-cli.jar enc <inputFile> <outputFile> <publicKeyRingFile>`
- **Functionality**:
  - Reads the public key from the `<publicKeyRingFile>`.
  - Encrypts the contents of the `<inputFile>`.
  - Saves the encrypted data to the `<outputFile>`.

### 3.3. Decryption (`dec`)

- **Usage**: `java -jar gpg-cli.jar dec <inputEncryptedFile> <outputFile> <secretKeyRingFile> <password>`
- **Functionality**:
  - Reads the secret key ring from the `<secretKeyRingFile>`.
  - Decrypts the contents of the `<inputEncryptedFile>` using the provided `<password>`.
  - Saves the decrypted data to the `<outputFile>`.

## 4. Core Services

The application's logic is encapsulated in several key services:

- **`GPGKeyService`**: Handles the generation of GPG key pairs.
- **`GPGEncryptionService`**: Manages the encryption of data using a public key. It uses Bouncy Castle to perform PGP encryption, including data compression and integrity checking.
- **`GPGDecryptionService`**: Manages the decryption of data using a secret key and password. It handles finding the correct private key and decompressing the data.
- **`GPGFileService`**: Provides file-based encryption and decryption functionalities, used by the CLI.

## 5. Security and Configuration

- **`SecurityConfig.java`**: Ensures that the Bouncy Castle security provider is initialized at startup.
- **`GPGConfig.java`**: Contains configuration constants for the GPG operations, such as symmetric and compression algorithms.

## 6. Encryption Model: Asymmetric and Symmetric (Hybrid)

The GPG encryption used in this application is **asymmetric** in principle, but it operates using a **hybrid encryption** model. This is a standard practice for PGP/GPG.

Here’s how it works:

1.  **Symmetric Encryption for Data**: The actual data (the message or file) is encrypted using a fast and efficient **symmetric** algorithm (like AES-256). A new, single-use symmetric key (often called a "session key") is generated for this purpose.

2.  **Asymmetric Encryption for the Key**: The session key itself is then encrypted using the recipient's **public key** (asymmetric encryption). Because the session key is very small, this process is very fast.

3.  **Bundling**: The encrypted session key and the symmetrically encrypted data are bundled together into a single PGP message.

When the recipient decrypts the message:
1.  They use their **private key** to decrypt the small session key.
2.  They then use the decrypted session key to decrypt the actual data.

This hybrid approach provides the best of both worlds:
-   **Security**: The use of public/private key pairs (asymmetric) ensures that only the intended recipient can decrypt the session key and, therefore, the message.
-   **Performance**: The bulk of the data is encrypted using a much faster symmetric algorithm.

So, while you share public and private keys (asymmetric), the core data encryption is symmetric.

## 7. Real-World Example: Bank and Corporate Client

This scenario illustrates how the GPG process works in a practical business context.

**Objective**: A corporate client needs to securely send a sensitive financial report to their bank.

### Step 1: Key Generation (The Bank)

1.  The **Bank** needs to receive encrypted files, so they generate a GPG key pair using the CLI:
    ```bash
    java -jar gpg-cli.jar gen bank-public.key bank-secret.key
    ```
2.  This command creates two files:
    *   `bank-public.key`: The public key, which can be shared openly.
    *   `bank-secret.key`: The private key, which the bank **must keep secret and secure**.

### Step 2: Public Key Sharing

1.  The **Bank** sends its public key (`bank-public.key`) to the **Corporate Client**. This can be done over any channel (e.g., email), as the public key is not secret.

### Step 3: Encryption (The Corporate Client)

1.  The **Corporate Client** has a sensitive file, `financial-report.txt`, that they need to send to the bank.
2.  They use the **Bank's public key** to encrypt the file using the CLI:
    ```bash
    java -jar gpg-cli.jar enc financial-report.txt encrypted-report.gpg bank-public.key
    ```
3.  This creates an encrypted file, `encrypted-report.gpg`. This file can only be decrypted by someone who has the corresponding private key (`bank-secret.key`).

### Step 4: Secure File Transfer

1.  The **Corporate Client** sends the encrypted file (`encrypted-report.gpg`) to the **Bank**. Even if this file is intercepted, its contents are unreadable without the bank's private key.

### Step 5: Decryption (The Bank)

1.  The **Bank** receives the `encrypted-report.gpg` file.
2.  They use their **secret key** and the password they set during key generation to decrypt the file:
    ```bash
    java -jar gpg-cli.jar dec encrypted-report.gpg decrypted-report.txt bank-secret.key <password>
    ```
3.  This command decrypts the file and saves its contents to `decrypted-report.txt`. The bank can now securely access the financial report.

This process ensures that the data remains confidential and can only be read by the intended recipient (the bank).

This process flow provides a comprehensive overview of the GPG Encryption Demo application, covering both its web-based and command-line functionalities.
