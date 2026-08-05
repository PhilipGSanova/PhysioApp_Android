# Set the Android SDK path for this session
$env:ANDROID_HOME="C:\Users\pgs_2\AppData\Local\Android\Sdk"
$env:PATH += ";$env:ANDROID_HOME\platform-tools"
$env:PATH += ";$env:ANDROID_HOME\build-tools"

Write-Host "Android SDK Path set to: $env:ANDROID_HOME" -ForegroundColor Green
Write-Host "Starting Appium Server..." -ForegroundColor Cyan

# Start Appium
npx appium
