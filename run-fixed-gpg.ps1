# This script navigates to the correct directory, extracts the JAR,
# and runs the GPG demo with the necessary Java options.

# --- Configuration ---
$AppName = "gpg-encryption-demo"
$JarFile = "$AppName-1.0-SNAPSHOT.jar"
$WorkDir = "working-gpg-app"
$Port = 8099

# --- Stop any previous instances ---
Write-Host "Stopping any old running instances of the GPG demo..."
Get-Process java | Where-Object { $_.Path -like "*$AppName*" } | Stop-Process -Force -ErrorAction SilentlyContinue

# --- Prepare Directory ---
Write-Host "Setting up a clean directory at '$WorkDir'..."
Remove-Item $WorkDir -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Name $WorkDir | Out-Null
Set-Location $WorkDir

# --- Extract JAR ---
Write-Host "Extracting application from ../target/$JarFile..."
jar -xf ../target/$JarFile
if ($LASTEXITCODE -ne 0) {
    Write-Error "Failed to extract JAR. Make sure you are in the root of the 'gpg-encryption-demo' project."
    exit 1
}

# --- Run Application ---
Write-Host "Starting the GPG Application on port $Port..."
Write-Host "This window will now run the server. Open a NEW PowerShell window to test the API."

# Define Java arguments
$JvmArgs = "-Dorg.bouncycastle.bc.unsupported.jce=true"
$ClassPath = ".;BOOT-INF/classes;BOOT-INF/lib/*"
$MainClass = "com.example.gpg.GPGApplication"
$AppArgs = "--server.port=$Port"

# Execute the command
java $JvmArgs -cp $ClassPath $MainClass $AppArgs
