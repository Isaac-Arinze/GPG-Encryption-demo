@echo off
REM Simple GPG CLI - Direct JAR execution
setlocal enabledelayedexpansion

echo GPG CLI Demo - Simple File Encryption Test
echo ============================================
echo.

REM Test if working directory exists
if not exist "working-gpg-app" (
    echo ERROR: working-gpg-app directory not found. Please run the application first.
    goto :end
)

echo Step 1: Generating GPG key pair...
echo -------------------------------------
java -Dorg.bouncycastle.bc.unsupported.jce=true -Dorg.bouncycastle.allow_jce=true -cp "working-gpg-app;working-gpg-app/BOOT-INF/classes;working-gpg-app/BOOT-INF/lib/*" com.example.gpg.cli.GPGCli gen keys/public.key keys/private.key

if %ERRORLEVEL% EQU 0 (
    echo ✓ Key pair generation successful
) else (
    echo ✗ Key pair generation failed
    goto :end
)

echo.
echo Step 2: Encrypting sample file...
echo ----------------------------------
java -Dorg.bouncycastle.bc.unsupported.jce=true -Dorg.bouncycastle.allow_jce=true -cp "working-gpg-app;working-gpg-app/BOOT-INF/classes;working-gpg-app/BOOT-INF/lib/*" com.example.gpg.cli.GPGCli enc input/message.txt output/encrypted.txt.gpg keys/public.key

if %ERRORLEVEL% EQU 0 (
    echo ✓ File encryption successful
) else (
    echo ✗ File encryption failed
    goto :end
)

echo.
echo Step 3: Decrypting file...
echo -------------------------
java -Dorg.bouncycastle.bc.unsupported.jce=true -Dorg.bouncycastle.allow_jce=true -cp "working-gpg-app;working-gpg-app/BOOT-INF/classes;working-gpg-app/BOOT-INF/lib/*" com.example.gpg.cli.GPGCli dec output/encrypted.txt.gpg output/decrypted.txt keys/private.key pass

if %ERRORLEVEL% EQU 0 (
    echo ✓ File decryption successful
) else (
    echo ✗ File decryption failed
    goto :end
)

echo.
echo Step 4: Verifying results...
echo ----------------------------
if exist "keys\public.key" echo ✓ Public key created: keys\public.key
if exist "keys\private.key" echo ✓ Private key created: keys\private.key
if exist "output\encrypted.txt.gpg" (
    echo ✓ Encrypted file created: output\encrypted.txt.gpg
    for %%A in ("output\encrypted.txt.gpg") do echo   Size: %%~zA bytes
) else (
    echo ✗ Encrypted file not found
)

if exist "output\decrypted.txt" (
    echo ✓ Decrypted file created: output\decrypted.txt
    echo.
    echo Content comparison:
    echo -------------------
    echo Original file:
    if exist "input\message.txt" (
        type "input\message.txt"
    ) else (
        echo Original file not found
    )
    echo.
    echo Decrypted file:
    type "output\decrypted.txt"
    echo.
    echo ✓ GPG ENCRYPTION/DECRYPTION TEST COMPLETED SUCCESSFULLY!
) else (
    echo ✗ Decrypted file not found
)

:end
echo.
echo Press any key to exit...
pause > nul
