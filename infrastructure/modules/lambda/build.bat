@echo off
setlocal

cd /d "%~dp0"

set "SOURCE=lambdaPayment.py"
set "OUTPUT=lambdaPaymentCode.zip"

if not exist "%SOURCE%" (
  echo error: %SOURCE% not found in %CD% 1>&2
  exit /b 1
)

if exist "%OUTPUT%" del /q "%OUTPUT%"

powershell -NoProfile -Command "Compress-Archive -Path '%SOURCE%' -DestinationPath '%OUTPUT%' -Force"
if errorlevel 1 (
  echo error: Compress-Archive failed 1>&2
  exit /b 1
)

echo built %OUTPUT% from %SOURCE%
endlocal
