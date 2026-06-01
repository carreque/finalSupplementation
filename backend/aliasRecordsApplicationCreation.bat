@echo off
setlocal

REM Domain + hosted zone come from the shared ..\deploy.env (DOMAIN, HOSTED_ZONE_ID).
if exist "..\deploy.env" for /f "usebackq eol=# tokens=1,* delims==" %%a in ("..\deploy.env") do set "%%a=%%b"
if not defined DOMAIN set "DOMAIN=carloscloudengineer.com"
set "LB_NAME_PREFIX=k8s-bootcampdev"
set "AWS_REGION=us-east-1"

REM ===== Prompt for AWS credentials and authenticate =====
echo AWS authentication required.

set "AWS_ACCESS_KEY_ID="
set /p "AWS_ACCESS_KEY_ID=AWS Access Key ID: "

set "AWS_SECRET_ACCESS_KEY="
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "$s = Read-Host 'AWS Secret Access Key' -AsSecureString; [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))"`) do set "AWS_SECRET_ACCESS_KEY=%%i"

set "AWS_DEFAULT_REGION=%AWS_REGION%"

echo Verifying AWS credentials
aws sts get-caller-identity >nul 2>&1
if errorlevel 1 goto :auth_failed
echo AWS authentication successful.

if defined HOSTED_ZONE_ID (
    echo Using hosted zone ID from deploy.env: %HOSTED_ZONE_ID%
    goto :have_zone
)

echo Looking up Route53 hosted zone for %DOMAIN%

for /f "usebackq delims=" %%i in (`aws route53 list-hosted-zones-by-name --dns-name %DOMAIN% --query "HostedZones[?Name=='%DOMAIN%.'].Id | [0]" --output text`) do set "HOSTED_ZONE_ID=%%i"

if not defined HOSTED_ZONE_ID goto :no_zone
if "%HOSTED_ZONE_ID%"=="None" goto :no_zone

rem strip leading /hostedzone/ from the returned id
set "HOSTED_ZONE_ID=%HOSTED_ZONE_ID:/hostedzone/=%"

:have_zone
echo Hosted zone ID: %HOSTED_ZONE_ID%

echo Looking up ELB matching prefix %LB_NAME_PREFIX%

set "ELB_DNS_RAW="
set "ELB_ZONE_ID="
for /f "usebackq tokens=1,2" %%a in (`aws elbv2 describe-load-balancers --query "LoadBalancers[?starts_with(LoadBalancerName, '%LB_NAME_PREFIX%')] | [0].[DNSName, CanonicalHostedZoneId]" --output text`) do (
    set "ELB_DNS_RAW=%%a"
    set "ELB_ZONE_ID=%%b"
)

if not defined ELB_DNS_RAW goto :no_elb
if "%ELB_DNS_RAW%"=="None" goto :no_elb

set "ELB_DNS=dualstack.%ELB_DNS_RAW%"
echo Found ELB: %ELB_DNS%
echo ELB canonical hosted zone ID: %ELB_ZONE_ID%

call :ensure_alias %DOMAIN%
if errorlevel 1 exit /b 1

call :ensure_alias api.%DOMAIN%
if errorlevel 1 exit /b 1

echo Done.
exit /b 0


:ensure_alias
set "RECORD_NAME=%~1"
echo Upserting alias %RECORD_NAME% pointing to %ELB_DNS%

set "CHANGE_FILE=%TEMP%\route53-change-%RANDOM%.json"

(
    echo {
    echo   "Changes": [{
    echo     "Action": "UPSERT",
    echo     "ResourceRecordSet": {
    echo       "Name": "%RECORD_NAME%",
    echo       "Type": "A",
    echo       "AliasTarget": {
    echo         "HostedZoneId": "%ELB_ZONE_ID%",
    echo         "DNSName": "%ELB_DNS%",
    echo         "EvaluateTargetHealth": true
    echo       }
    echo     }
    echo   }]
    echo }
) > "%CHANGE_FILE%"

aws route53 change-resource-record-sets --hosted-zone-id %HOSTED_ZONE_ID% --change-batch file://"%CHANGE_FILE%"
set "RC=%ERRORLEVEL%"

del "%CHANGE_FILE%"
exit /b %RC%


:auth_failed
echo ERROR: AWS authentication failed. Check the credentials and try again.
exit /b 1

:no_zone
echo ERROR: Hosted zone for %DOMAIN% not found
exit /b 1

:no_elb
echo ERROR: No ELB found with name starting with %LB_NAME_PREFIX%
exit /b 1
