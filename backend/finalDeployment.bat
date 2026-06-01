@echo off
setlocal

REM Unified deployment: SQS config -> ingress cert -> image build/push -> EKS/RDS bootstrap -> Helm release
REM TODO: check that kubectl and helm are installed beforehand

REM ===================== Configuration =====================
set "AWS_REGION=us-east-1"
set "NAMESPACE=bootcamp"

REM ECR_REGISTRY is derived from the authenticated AWS account in Step 0.
set "ECR_REPO=final-supplementation-be"
set "IMAGE_NAME=final-supplementation-be"
set "IMAGE_TAG=latest"

set "EKS_CLUSTER=final-supplementation-eks"
set "RELEASE=fp-be"

set "RDS_INSTANCE_ID=final-supplementation"
set "RDS_DATABASE=final_supplementation"
set "BOOTSTRAP_SECRET=rds-bootstrap-credentials"
set "BOOTSTRAP_JOB=rds-bootstrap"
set "SEED_JOB=rds-seed"
set "SEED_CONFIGMAP=fp-seed"
set "DATA_SQL=src\main\resources\data.sql"
set "DB_CONN_CONFIGMAP=fp-db-conn"

set "SQS_QUEUE_NAME=payment-process-sqs.fifo"
set "PROPS_FILE=src\main\resources\application.properties"
set "PROPERTY_KEY=aws.sqs.queue-url"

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

REM ===== Step 1: Populate SQS queue URL (must run before the image is built) =====
echo Looking up SQS queue URL for %SQS_QUEUE_NAME% in region %AWS_REGION%

set "QUEUE_URL="
for /f "usebackq delims=" %%i in (`aws sqs get-queue-url --queue-name %SQS_QUEUE_NAME% --region %AWS_REGION% --query "QueueUrl" --output text 2^>nul`) do set "QUEUE_URL=%%i"

if not defined QUEUE_URL goto :no_queue
if "%QUEUE_URL%"=="None" goto :no_queue

echo Found queue URL: %QUEUE_URL%

if not exist "%PROPS_FILE%" goto :no_props

echo Updating %PROPERTY_KEY% in %PROPS_FILE%

powershell -NoProfile -Command "$p='%PROPS_FILE%'; $u='%QUEUE_URL%'; $k='%PROPERTY_KEY%'; $pat='(?m)^' + [regex]::Escape($k) + '=.*$'; $rep=$k + '=' + $u; $c=Get-Content -Raw $p; $nl=[Environment]::NewLine; if ($c -match $pat) { [IO.File]::WriteAllText($p, ($c -replace $pat, $rep)) } else { if ($c -and $c[-1] -ne [char]10) { $c += $nl }; [IO.File]::WriteAllText($p, $c + $rep + $nl) }"
if errorlevel 1 goto :sqs_update_failed

REM ===== Step 2: Resolve the ACM certificate ARN (must run before Helm install) =====
echo Fetching ACM certificate ARN for %CERT_DOMAIN%

set "CERT_ARN="
for /f "usebackq delims=" %%i in (`aws acm list-certificates --region %AWS_REGION% --query "CertificateSummaryList[?DomainName=='%CERT_DOMAIN%'].CertificateArn" --output text`) do set "CERT_ARN=%%i"

if not defined CERT_ARN goto :no_cert

echo Found certificate ARN: %CERT_ARN%

echo Updating certificateArn field in %DEV_VALUES%

powershell -NoProfile -Command "(Get-Content %DEV_VALUES%) -replace '^(\s*certificateArn:\s*).*', '${1}\"%CERT_ARN%\"' | Set-Content %DEV_VALUES% -Encoding utf8"

echo Updating serviceAccount.roleArn account ID in %DEV_VALUES%

powershell -NoProfile -Command "(Get-Content %DEV_VALUES%) -replace '(arn:aws:iam::)\d{12}(:role/final-supplementation-app-rds-role)', '${1}%AWS_ACCOUNT_ID%${2}' | Set-Content %DEV_VALUES% -Encoding utf8"

echo Updating ingress host to api.%CERT_DOMAIN% in %DEV_VALUES%

REM Scope to the ingress: block so the db.host line is left untouched
powershell -NoProfile -Command "$p='%DEV_VALUES%'; $h='api.%CERT_DOMAIN%'; $lines=Get-Content $p; $in=$false; for($i=0;$i -lt $lines.Count;$i++){ if($lines[$i] -match '^\S'){ $in=$lines[$i] -match '^ingress:' }; if($in -and $lines[$i] -match '^(\s*host:\s*).*'){ $lines[$i]=$Matches[1]+'\"'+$h+'\"' } }; Set-Content $p $lines -Encoding utf8"

REM ===== Step 3: Build and push the image to ECR =====
echo Login to ECR

aws ecr get-login-password --region %AWS_REGION% | docker login --username AWS --password-stdin %ECR_REGISTRY%

echo Building image

docker build -t %IMAGE_NAME%:%IMAGE_TAG% .

echo Tagging image

docker tag %IMAGE_NAME%:%IMAGE_TAG% %ECR_REGISTRY%/%ECR_REPO%:%IMAGE_TAG%

echo Pushing image

docker push %ECR_REGISTRY%/%ECR_REPO%:%IMAGE_TAG%

REM ===== Step 4: Point kubectl at the EKS cluster =====
echo Updating EKS configuration

aws eks update-kubeconfig --region %AWS_REGION% --name %EKS_CLUSTER%

REM ===== Step 5: Ensure the namespace exists =====
echo Checking if namespace exist

kubectl get namespace %NAMESPACE% >nul 2>&1

if errorlevel 1 (
    echo Namespace %NAMESPACE% does not exist, creating it
    kubectl create namespace %NAMESPACE%
) else (
    echo Namespace %NAMESPACE% already exists
)

REM ===== Step 6: Bootstrap RDS (granting rds_iam to master user) =====
echo Bootstrapping RDS (granting rds_iam to master user)

for /f "usebackq delims=" %%i in (`aws rds describe-db-instances --db-instance-identifier %RDS_INSTANCE_ID% --query "DBInstances[0].MasterUserSecret.SecretArn" --output text`) do set "SECRET_ARN=%%i"

if "%SECRET_ARN%"=="" goto :rds_secret_missing
if "%SECRET_ARN%"=="None" goto :rds_secret_missing

for /f "usebackq delims=" %%i in (`aws rds describe-db-instances --db-instance-identifier %RDS_INSTANCE_ID% --query "DBInstances[0].Endpoint.Address" --output text`) do set "RDS_ENDPOINT=%%i"

for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "(aws secretsmanager get-secret-value --secret-id $env:SECRET_ARN --query SecretString --output text | ConvertFrom-Json).username"`) do set "DB_USERNAME=%%i"
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "(aws secretsmanager get-secret-value --secret-id $env:SECRET_ARN --query SecretString --output text | ConvertFrom-Json).password"`) do set "DB_PASSWORD=%%i"

powershell -NoProfile -Command "kubectl create secret generic %BOOTSTRAP_SECRET% --namespace %NAMESPACE% --from-literal=PGHOST=$env:RDS_ENDPOINT --from-literal=PGPORT=5432 --from-literal=PGDATABASE=$env:RDS_DATABASE --from-literal=PGUSER=$env:DB_USERNAME --from-literal=PGPASSWORD=$env:DB_PASSWORD --from-literal=PGSSLMODE=require --dry-run=client -o yaml | kubectl apply -f -"

REM Persistent, non-secret DB connection params for the IAM-auth jobs (seed/reset).
REM Built from the live RDS endpoint so the job YAMLs never hardcode it. Kept across runs
REM so the manual reset job can run any time after a deploy.
powershell -NoProfile -Command "kubectl create configmap %DB_CONN_CONFIGMAP% --namespace %NAMESPACE% --from-literal=PGHOST=$env:RDS_ENDPOINT --from-literal=PGPORT=5432 --from-literal=PGDATABASE=$env:RDS_DATABASE --from-literal=PGUSER=$env:DB_USERNAME --from-literal=PGSSLMODE=require --from-literal=AWS_REGION=%AWS_REGION% --dry-run=client -o yaml | kubectl apply -f -"

kubectl delete job %BOOTSTRAP_JOB% -n %NAMESPACE% --ignore-not-found
kubectl apply -f .\kubernetes\bootstrap\rds-bootstrap-job.yaml -n %NAMESPACE%

kubectl wait --for=condition=complete --timeout=180s job/%BOOTSTRAP_JOB% -n %NAMESPACE%
if errorlevel 1 (
    echo WARNING: rds-bootstrap did not report completion. The grant may already have been applied on a previous run. Logs:
    kubectl logs -n %NAMESPACE% job/%BOOTSTRAP_JOB% --tail=200
    echo Continuing with deployment.
) else (
    kubectl logs -n %NAMESPACE% job/%BOOTSTRAP_JOB% --tail=20
)

kubectl delete job %BOOTSTRAP_JOB% -n %NAMESPACE% --ignore-not-found
kubectl delete secret %BOOTSTRAP_SECRET% -n %NAMESPACE% --ignore-not-found

goto :rds_bootstrap_done

:rds_secret_missing
echo ERROR: RDS instance %RDS_INSTANCE_ID% has no managed master user secret. Is manage_master_user_password enabled?
exit /b 1

:rds_bootstrap_done

REM ===== Step 7: Install or upgrade the Helm release =====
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

REM ===== Step 8: Seed the database once (after the schema exists) =====
REM App pods create the schema via ddl-auto=update; they no longer seed (sql.init.mode=never).
REM Seeding runs here as a single writer so the 2 replicas cannot race on data.sql.
echo Waiting for the deployment to become available
kubectl rollout status deployment/%RELEASE% -n %NAMESPACE% --timeout=300s
if errorlevel 1 goto :rollout_failed

echo Publishing data.sql as configmap %SEED_CONFIGMAP%
kubectl create configmap %SEED_CONFIGMAP% --from-file=data.sql=%DATA_SQL% -n %NAMESPACE% --dry-run=client -o yaml | kubectl apply -f -

echo Running seed job %SEED_JOB%
kubectl delete job %SEED_JOB% -n %NAMESPACE% --ignore-not-found
kubectl apply -f .\kubernetes\bootstrap\rds-seed-job.yaml -n %NAMESPACE%

kubectl wait --for=condition=complete --timeout=180s job/%SEED_JOB% -n %NAMESPACE%
if errorlevel 1 (
    echo WARNING: seed job did not report completion. Logs:
    kubectl logs -n %NAMESPACE% job/%SEED_JOB% --tail=200
) else (
    kubectl logs -n %NAMESPACE% job/%SEED_JOB% --tail=20
)

echo Cleaning up seed resources
kubectl delete job %SEED_JOB% -n %NAMESPACE% --ignore-not-found
kubectl delete configmap %SEED_CONFIGMAP% -n %NAMESPACE% --ignore-not-found

echo Deployment complete.
exit /b 0

REM ===================== Error handlers =====================
:auth_failed
echo ERROR: AWS authentication failed. Check the credentials and try again.
exit /b 1

:no_queue
echo ERROR: SQS queue %SQS_QUEUE_NAME% not found in region %AWS_REGION%
exit /b 1

:no_props
echo ERROR: Properties file %PROPS_FILE% not found
exit /b 1

:sqs_update_failed
echo ERROR: Failed to update %PROPS_FILE%
exit /b 1

:no_cert
echo ERROR: No certificate found for domain %CERT_DOMAIN%
exit /b 1

:rollout_failed
echo ERROR: Deployment %RELEASE% did not become available. Skipping seed. Check pod logs:
kubectl get pods -n %NAMESPACE% -l app=%RELEASE%
exit /b 1
