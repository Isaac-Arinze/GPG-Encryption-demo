@echo off
REM GPG CLI Runner - Simple batch script for Java 21 compatibility

echo GPG CLI Runner - Starting CLI with Java 21 configuration...
echo.

REM Set Java environment vars to bypass Bouncy Castle verification
set JAVA_OPTS=-Dorg.bouncycastle.bc.unsupported.jce=true -Dorg.bouncycastle.allow_jce=true
set JAVA_TOOL_OPTIONS=%JAVA_OPTS%

REM Navigate to working directory
REM cd working-gpg-app

REM Execute the CLI with extracted classpath
echo Executing GPG CLI...
echo Command: java -cp "working-gpg-app;working-gpg-app/BOOT-INF/classes;working-gpg-app/BOOT-INF/lib/*" com.example.gpg.cli.GPGCli %*
java -cp "working-gpg-app;working-gpg-app/BOOT-INF/classes;working-gpg-app/BOOT-INF/lib/*" com.example.gpg.cli.GPGCli %*

echo.
if %ERRORLEVEL% EQU 0 (
    echo CLI operation completed successfully!
) else (
    echo CLI operation failed. Error code: %ERRORLEVEL%
)

echo.
echo Press any key to exit...
pause > nul
