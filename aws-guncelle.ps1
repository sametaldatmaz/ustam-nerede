# Ustam Nerede - AWS'ye yeni sürüm yükler
# Paketi derler (aws-paket.ps1), S3'e gönderir ve Elastic Beanstalk ortamını yeni sürüme geçirir.
# Gerekli: AWS CLI ve 'aws configure' ile girilmiş erişim anahtarı.
# Çalıştırma:  powershell -ExecutionPolicy Bypass -File .\aws-guncelle.ps1

$ErrorActionPreference = 'Stop'
$aws = 'C:\Program Files\Amazon\AWSCLIV2\aws.exe'
$bolge = 'eu-north-1'
$kova = 'elasticbeanstalk-eu-north-1-423714263646'
$uygulama = 'ustam-nerede'
$ortam = 'ustam-nerede-env'

& (Join-Path $PSScriptRoot 'aws-paket.ps1')

$surum = 'v' + (Get-Date -Format 'yyyyMMdd-HHmmss')
$anahtar = "ustam-nerede/$surum.jar"

Write-Host "S3'e yükleniyor: $anahtar"
& $aws s3 cp (Join-Path $PSScriptRoot 'aws\ustam-nerede.jar') "s3://$kova/$anahtar" --region $bolge --only-show-errors
if ($LASTEXITCODE -ne 0) { throw 'S3 yüklemesi başarısız' }

& $aws elasticbeanstalk create-application-version --region $bolge --application-name $uygulama `
    --version-label $surum --source-bundle "S3Bucket=$kova,S3Key=$anahtar" --output text --query 'ApplicationVersion.VersionLabel'
if ($LASTEXITCODE -ne 0) { throw 'sürüm oluşturulamadı' }

& $aws elasticbeanstalk update-environment --region $bolge --environment-name $ortam --version-label $surum `
    --output text --query 'Status'
if ($LASTEXITCODE -ne 0) { throw 'ortam güncellenemedi' }

Write-Host 'Dağıtım bekleniyor (birkaç dakika)...'
& $aws elasticbeanstalk wait environment-updated --region $bolge --environment-names $ortam
& $aws elasticbeanstalk describe-environments --region $bolge --environment-names $ortam `
    --query 'Environments[0].[VersionLabel,Status,Health]' --output text
Write-Host 'Bitti: https://dsc1qfu3sjdl4.cloudfront.net'
