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
