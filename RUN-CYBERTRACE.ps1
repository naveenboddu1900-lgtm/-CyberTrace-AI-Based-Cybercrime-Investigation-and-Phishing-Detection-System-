$ErrorActionPreference = "Stop"

if (-not (Test-Path ".\pom.xml")) {
    throw "Run this script from the CyberTrace-Full directory containing pom.xml."
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java was not found. Install Java 17 and reopen PowerShell."
}
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw "Maven was not found. Install Maven 3.9+ and reopen PowerShell."
}

$javaVersion = (java -version 2>&1 | Select-Object -First 1).ToString()
Write-Host "Java: $javaVersion"

$vt = [Environment]::GetEnvironmentVariable("VIRUSTOTAL_API_KEY", "User")
if ($vt) { $env:VIRUSTOTAL_API_KEY = $vt }
$ai = [Environment]::GetEnvironmentVariable("AI_API_KEY", "User")
if ($ai) { $env:AI_API_KEY = $ai }

Write-Host "Building CyberTrace..." -ForegroundColor Cyan
mvn clean package
if ($LASTEXITCODE -ne 0) { throw "Maven build failed. See the error output above." }

Write-Host "Starting CyberTrace at http://localhost:8080 ..." -ForegroundColor Green
mvn spring-boot:run
