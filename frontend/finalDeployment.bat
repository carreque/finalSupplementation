@echo off
setlocal

REM Unified deployment: ingress cert -> image build/push -> EKS bootstrap -> Helm release
REM TODO: check that kubectl and helm are installed beforehand

REM ===================== Configuration =====================
set "AWS_REGION=us-east-1"
set "NAMESPACE=bootcamp"

REM ECR_REGISTRY is derived from the authenticated AWS account in Step 0.
set "ECR_REPO=final-supplementation-ui"
set "IMAGE_NAME=final-supplementation-ui"
set "IMAGE_TAG=latest"

set "EKS_CLUSTER=final-supplementation-eks"
set "RELEASE=fp-ui"

REM Domain comes from the shared ..\deploy.env (DOMAIN). Falls back to the
REM reference domain if the file or value is absent.
if exist "..\deploy.env" for /f "usebackq eol=# tokens=1,* delims==" %%a in ("..\deploy.env") do set "%%a=%%b"
if not defined DOMAIN set "DOMAIN=carloscloudengineer.com"
set "CERT_DOMAIN=%DOMAIN%"
set "DEV_VALUES=kubernetes\values\dev.yaml"

REM ===== Step 0: Prompt for AWS credentials and authenticate =====
echo AWS authentication required before deployment.

set "AWS_ACCESS_KEY_ID="
set /p "AWS_ACCESS_KEY_ID=AWS Access Key ID: "

set "AWS_SECRET_ACCESS_KEY="
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "$s = Read-Host 'AWS Secret Access Key' -AsSecureString; [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))"`) do set "AWS_SECRET_ACCESS_KEY=%%i"

set "AWS_DEFAULT_REGION=%AWS_REGION%"

echo Verifying AWS credentials
set "AWS_ACCOUNT_ID="
for /f "usebackq delims=" %%i in (`aws sts get-caller-identity --query Account --output text 2^>nul`) do set "AWS_ACCOUNT_ID=%%i"
if not defined AWS_ACCOUNT_ID goto :auth_failed
if "%AWS_ACCOUNT_ID%"=="None" goto :auth_failed
echo AWS authentication successful (account %AWS_ACCOUNT_ID%).

REM Derive the ECR registry from the authenticated account
set "ECR_REGISTRY=%AWS_ACCOUNT_ID%.dkr.ecr.%AWS_REGION%.amazonaws.com"

REM ===== Step 1: Resolve the ACM certificate ARN (must run before Helm install) =====
echo Fetching ACM certificate ARN for %CERT_DOMAIN%

set "CERT_ARN="
for /f "usebackq delims=" %%i in (`aws acm list-certificates --region %AWS_REGION% --query "CertificateSummaryList[?DomainName=='%CERT_DOMAIN%'].CertificateArn" --output text`) do set "CERT_ARN=%%i"

if not defined CERT_ARN goto :no_cert

echo Found certificate ARN: %CERT_ARN%

echo Updating certificateArn field in %DEV_VALUES%

powershell -NoProfile -Command "(Get-Content %DEV_VALUES%) -replace '^(\s*certificateArn:\s*).*', '${1}\"%CERT_ARN%\"' | Set-Content %DEV_VALUES% -Encoding utf8"

echo Updating ingress host to %CERT_DOMAIN% in %DEV_VALUES%

powershell -NoProfile -Command "(Get-Content %DEV_VALUES%) -replace '^(\s*host:\s*).*', '${1}\"%CERT_DOMAIN%\"' | Set-Content %DEV_VALUES% -Encoding utf8"

REM ===== Step 1b: Bake the domain into the frontend source (compiled into the image) =====
echo Injecting domain into frontend build config (api.%CERT_DOMAIN%)

powershell -NoProfile -Command "(Get-Content src\environments\environment.ts) -replace '(apiBaseUrl:\s*'')[^'']*('')', '${1}https://api.%CERT_DOMAIN%${2}' | Set-Content src\environments\environment.ts -Encoding utf8"
powershell -NoProfile -Command "(Get-Content src\server.ts) -replace '(const allowedHost = '')[^'']*('')', '${1}%CERT_DOMAIN%${2}' | Set-Content src\server.ts -Encoding utf8"

REM ===== Step 2: Build and push the image to ECR =====
echo Login to ECR

aws ecr get-login-password --region %AWS_REGION% | docker login --username AWS --password-stdin %ECR_REGISTRY%

echo Building image

docker build -t %IMAGE_NAME%:%IMAGE_TAG% .

echo Tagging image

docker tag %IMAGE_NAME%:%IMAGE_TAG% %ECR_REGISTRY%/%ECR_REPO%:%IMAGE_TAG%

echo Pushing image

docker push %ECR_REGISTRY%/%ECR_REPO%:%IMAGE_TAG%

REM ===== Step 3: Point kubectl at the EKS cluster =====
echo Updating EKS configuration

aws eks update-kubeconfig --region %AWS_REGION% --name %EKS_CLUSTER%

REM ===== Step 4: Ensure the namespace exists =====
echo Checking if namespace exist

kubectl get namespace %NAMESPACE% >nul 2>&1

if errorlevel 1 (
    echo Namespace %NAMESPACE% does not exist, creating it
    kubectl create namespace %NAMESPACE%
) else (
    echo Namespace %NAMESPACE% already exists
)

REM ===== Step 5: Install or upgrade the Helm release =====
echo Checking if previous helm releases already exist on the cluster

helm list -n %NAMESPACE% | findstr %RELEASE% >nul 2>&1

if errorlevel 1 (
    echo Release %RELEASE% does not exist, creating it
    helm install %RELEASE% --set-string ecrRepo="%ECR_REGISTRY%/%ECR_REPO%" --set-string imageTag="%IMAGE_TAG%" .\kubernetes\ -f .\kubernetes\values\common.yaml -f .\kubernetes\values\dev.yaml -n %NAMESPACE%
) else (
    echo Release %RELEASE% already exists. Uninstalling the current version
    helm uninstall %RELEASE% -n %NAMESPACE%

    echo Installing new release version with Helm
    helm install %RELEASE% --set-string ecrRepo="%ECR_REGISTRY%/%ECR_REPO%" --set-string imageTag="%IMAGE_TAG%" .\kubernetes\ -f .\kubernetes\values\common.yaml -f .\kubernetes\values\dev.yaml -n %NAMESPACE%
)

echo Deployment complete.
exit /b 0

REM ===================== Error handlers =====================
:auth_failed
echo ERROR: AWS authentication failed. Check the credentials and try again.
exit /b 1

:no_cert
echo ERROR: No certificate found for domain %CERT_DOMAIN%
exit /b 1
