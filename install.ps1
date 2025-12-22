# FlowPulse Installation Script for Windows
# This script builds FlowPulse and sets up a 'flowpulse' command

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$InstallDir = "$env:USERPROFILE\.flowpulse"
$JarName = "flowpulse.jar"

Write-Host "🚀 Installing FlowPulse..." -ForegroundColor Cyan

# Check for Java
try {
    $javaVersion = (java -version 2>&1 | Select-String -Pattern '"(\d+)' | ForEach-Object { $_.Matches.Groups[1].Value })
    if ([int]$javaVersion -lt 21) {
        Write-Host "❌ Java 21 or higher is required. Found: Java $javaVersion" -ForegroundColor Red
        exit 1
    }
    Write-Host "✅ Java $javaVersion detected" -ForegroundColor Green
} catch {
    Write-Host "❌ Java is not installed. Please install Java 21 or higher." -ForegroundColor Red
    exit 1
}

# Build the project
Write-Host "📦 Building FlowPulse..." -ForegroundColor Cyan
Push-Location $ScriptDir
try {
    & .\gradlew.bat build -q
    if ($LASTEXITCODE -ne 0) {
        throw "Build failed"
    }
} finally {
    Pop-Location
}

# Create installation directory
if (-not (Test-Path $InstallDir)) {
    New-Item -ItemType Directory -Path $InstallDir | Out-Null
}

# Copy JAR to installation directory
Copy-Item "$ScriptDir\app\build\libs\app.jar" "$InstallDir\$JarName" -Force
Write-Host "✅ JAR installed to $InstallDir\$JarName" -ForegroundColor Green

# Create batch file wrapper
$BatchContent = @"
@echo off
java -jar "$InstallDir\$JarName" %*
"@
$BatchPath = "$InstallDir\flowpulse.bat"
Set-Content -Path $BatchPath -Value $BatchContent
Write-Host "✅ Created wrapper script at $BatchPath" -ForegroundColor Green

# Add to PATH if not already present
$UserPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($UserPath -notlike "*$InstallDir*") {
    $NewPath = "$UserPath;$InstallDir"
    [Environment]::SetEnvironmentVariable("Path", $NewPath, "User")
    Write-Host "✅ Added $InstallDir to user PATH" -ForegroundColor Green
} else {
    Write-Host "✅ Installation directory already in PATH" -ForegroundColor Green
}

Write-Host ""
Write-Host "✨ Installation complete!" -ForegroundColor Green
Write-Host ""
Write-Host "To start using FlowPulse, either:" -ForegroundColor Yellow
Write-Host "  1. Restart your terminal, or"
Write-Host "  2. Run: `$env:Path = [Environment]::GetEnvironmentVariable('Path', 'User')"
Write-Host ""
Write-Host "Then use:" -ForegroundColor Yellow
Write-Host "  flowpulse --repo owner/repo --token <your-github-token>"
Write-Host ""