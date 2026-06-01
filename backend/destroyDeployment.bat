@echo off
setlocal

REM ===================== Configuration =====================
set "AWS_REGION=us-east-1"
set "NAMESPACE=bootcamp"
set "EKS_CLUSTER=final-supplementation-eks"

set "ECR_REPO_BE=final-supplementation-be"
set "ECR_REPO_UI=final-supplementation-ui"

set "RELEASE_BE=fp-be"
set "RELEASE_UI=fp-ui"

REM Domain + hosted zone come from the shared ..\deploy.env (DOMAIN, HOSTED_ZONE_ID),
REM matching aliasRecordsApplicationCreation. Falls back to the reference domain.
if exist "..\deploy.env" for /f "usebackq eol=# tokens=1,* delims==" %%a in ("..\deploy.env") do set "%%a=%%b"
if not defined DOMAIN set "DOMAIN=carloscloudengineer.com"

REM ===================== Confirmation =====================
echo This will DELETE every image in ECR repos %ECR_REPO_BE% and %ECR_REPO_UI%,
echo and UNINSTALL Helm releases %RELEASE_BE% and %RELEASE_UI% from namespace %NAMESPACE%.
set /p "CONFIRM=Type YES to continue: "
if /i not "%CONFIRM%"=="YES" (
    echo Aborted.
    exit /b 0
)

REM ===== Prompt for AWS credentials and authenticate =====
echo AWS authentication required before teardown.

set "AWS_ACCESS_KEY_ID="
set /p "AWS_ACCESS_KEY_ID=AWS Access Key ID: "

set "AWS_SECRET_ACCESS_KEY="
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "$s = Read-Host 'AWS Secret Access Key' -AsSecureString; [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))"`) do set "AWS_SECRET_ACCESS_KEY=%%i"

set "AWS_DEFAULT_REGION=%AWS_REGION%"

echo Verifying AWS credentials
aws sts get-caller-identity >nul 2>&1
if errorlevel 1 goto :auth_failed
echo AWS authentication successful.

REM ===== Point kubectl/helm at the EKS cluster =====
echo Updating EKS configuration
aws eks update-kubeconfig --region %AWS_REGION% --name %EKS_CLUSTER%

REM ===== Step 1: Delete all images in each ECR repository =====
call :delete_images %ECR_REPO_BE%
call :delete_images %ECR_REPO_UI%

REM ===== Step 2: Uninstall the Helm releases =====
echo Uninstalling Helm release %RELEASE_BE%
helm uninstall %RELEASE_BE% -n %NAMESPACE%

echo Uninstalling Helm release %RELEASE_UI%
helm uninstall %RELEASE_UI% -n %NAMESPACE%

REM ===== Step 3: Delete the Route53 alias records created by aliasRecordsApplicationCreation =====
if defined HOSTED_ZONE_ID (
    echo Using hosted zone ID from deploy.env: %HOSTED_ZONE_ID%
    goto :have_zone
)

echo Looking up Route53 hosted zone for %DOMAIN%
for /f "usebackq delims=" %%i in (`aws route53 list-hosted-zones-by-name --dns-name %DOMAIN% --query "HostedZones[?Name=='%DOMAIN%.'].Id | [0]" --output text`) do set "HOSTED_ZONE_ID=%%i"
if not defined HOSTED_ZONE_ID goto :no_zone_warn
if "%HOSTED_ZONE_ID%"=="None" goto :no_zone_warn
set "HOSTED_ZONE_ID=%HOSTED_ZONE_ID:/hostedzone/=%"

:have_zone
echo Hosted zone ID: %HOSTED_ZONE_ID%
call :delete_alias %DOMAIN%
call :delete_alias api.%DOMAIN%
goto :records_done

:no_zone_warn
echo WARNING: Could not resolve a hosted zone for %DOMAIN%; skipping Route53 record cleanup.

:records_done

echo Teardown complete.
exit /b 0

REM ===================== Error handlers =====================
:auth_failed
echo ERROR: AWS authentication failed. Check the credentials and try again.
exit /b 1

REM ===================== Subroutines =====================
:delete_images
set "REPO=%~1"
echo Deleting all images in ECR repository %REPO%
powershell -NoProfile -Command "$json = (aws ecr list-images --repository-name '%REPO%' --region '%AWS_REGION%' --query 'imageIds[*]' --output json | Out-String); if (-not $json.Trim()) { Write-Host 'No response for %REPO% (does the repository exist?)'; exit 0 }; $ids = $json | ConvertFrom-Json; if (@($ids).Count -gt 0) { $tmp = [IO.Path]::GetTempFileName(); Set-Content -Path $tmp -Value $json -Encoding ascii; aws ecr batch-delete-image --repository-name '%REPO%' --region '%AWS_REGION%' --image-ids file://$tmp | Out-Null; Remove-Item $tmp; Write-Host ('Deleted ' + @($ids).Count + ' image(s) from %REPO%') } else { Write-Host 'No images to delete in %REPO%' }"
exit /b 0

REM Deletes the Route53 A-alias record created by aliasRecordsApplicationCreation.
REM Reads the live record set back from Route53 and deletes it verbatim, so the
REM exact alias target is matched even after the ALB has already been torn down.
:delete_alias
set "RECORD_NAME=%~1"
echo Deleting Route53 alias record %RECORD_NAME%
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $zone='%HOSTED_ZONE_ID%'; $name='%RECORD_NAME%.'; $all = aws route53 list-resource-record-sets --hosted-zone-id $zone --output json | ConvertFrom-Json; $obj = $all.ResourceRecordSets | Where-Object { $_.Name -eq $name -and $_.Type -eq 'A' } | Select-Object -First 1; if (-not $obj) { Write-Host 'No A record found for %RECORD_NAME%; skipping'; exit 0 }; $batch = @{ Changes = @(@{ Action='DELETE'; ResourceRecordSet=$obj }) } | ConvertTo-Json -Depth 10; $tmp=[IO.Path]::GetTempFileName(); Set-Content -Path $tmp -Value $batch -Encoding ascii; aws route53 change-resource-record-sets --hosted-zone-id $zone --change-batch ('file://' + $tmp) | Out-Null; Remove-Item $tmp; Write-Host 'Deleted alias record %RECORD_NAME%'"
exit /b 0
