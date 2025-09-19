# CLI Runner script for GPG encryption/decryption
# Handles classpath issues and Java 21 compatibility

Write-Host "GPG CLI Runner - Starting CLI with proper configuration..." -ForegroundColor Green

# Set environment variables for Java 21 and Bouncy Castle
$env:JAVA_OPTS = "-Dorg.bouncycastle.bc.unsupported.jce=true"
$env:JAVA_TOOL_OPTIONS = "-Dorg.bouncycastle.bc.unsupported.jce=true -Djava.security.manager=allow"

# Determine current directory
$WorkDir = "working-gpg-app"
$BaseDir = Get-Location

# Check if working directory exists
if (!(Test-Path $WorkDir)) {
    Write-Host "Error: Working directory '$WorkDir' not found. Please run the application script first." -ForegroundColor Red
    exit 1
}

# Build classpath for Windows
$ClassPath = "$BaseDir\$WorkDir;$BaseDir\$WorkDir\BOOT-INF\classes"

# Get all JAR files in lib directory
$LibDir = "$BaseDir\$WorkDir\BOOT-INF\lib"
if (Test-Path $LibDir) {
    $JarFiles = Get-ChildItem -Path $LibDir -Filter "*.jar" | ForEach-Object { $_.FullName }
    $ClassPath += ";" + ($JarFiles -join ";")
}

Write-Host "Using classpath: $ClassPath" -ForegroundColor Yellow

# Main CLI function
function Invoke-GPGCli {
    param([string[]]$Arguments)

    $JavaArgs = @(
        "-cp", $ClassPath,
        "com.example.gpg.cli.GPGCli"
    ) + $Arguments

    Write-Host "Executing: java $($JavaArgs -join ' ')" -ForegroundColor Cyan

    try {
        & java @JavaArgs
        return $LASTEXITCODE
    }
    catch {
        Write-Host "Error running CLI: $_" -ForegroundColor Red
        return 1
    }
}

# Parse arguments
if ($args.Length -eq 0) {
    Write-Host "Usage: .\run-cli.ps1 <command> [arguments...]"
    Write-Host "Commands:"
    Write-Host "  gen <publicKey> <privateKey>    - Generate key pair"
    Write-Host "  enc <input> <output> <key>     - Encrypt file"
    Write-Host "  dec <input> <output> <key> <password> - Decrypt file"
    exit 0
}

# Execute CLI command
$exitCode = Invoke-GPGCli -Arguments $args

if ($exitCode -eq 0) {
    Write-Host "CLI operation completed successfully!" -ForegroundColor Green
} else {
    Write-Host "CLI operation failed with exit code: $exitCode" -ForegroundColor Red
}

exit $exitCode
