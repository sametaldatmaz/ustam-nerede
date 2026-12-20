# Ustam Nerede - AWS Elastic Beanstalk paketi
# Web sitesini derler, backend jar'ına gömer ve aws\ustam-nerede.jar olarak çıkarır.
# Çalıştırma:  powershell -ExecutionPolicy Bypass -File .\aws-paket.ps1

$ErrorActionPreference = 'Stop'
$kok = $PSScriptRoot

Write-Host '1/3 Web sitesi derleniyor (web/dist)...'
Push-Location (Join-Path $kok 'web')
try {
    if (-not (Test-Path 'node_modules')) { npm ci; if ($LASTEXITCODE -ne 0) { throw 'npm ci başarısız' } }
    $env:VITE_API_BASE_URL = '/api'
    npm run build
    if ($LASTEXITCODE -ne 0) { throw 'web derlemesi başarısız' }
} finally { Pop-Location }

Write-Host '2/3 Backend jar derleniyor (testler atlanır)...'
Push-Location $kok
try {
    & .\mvnw.cmd -q -B -DskipTests clean package
    if ($LASTEXITCODE -ne 0) { throw 'maven derlemesi başarısız' }
} finally { Pop-Location }

Write-Host '3/3 Paket kopyalanıyor...'
$cikti = Join-Path $kok 'aws'
New-Item -ItemType Directory -Force $cikti | Out-Null
$jar = Get-ChildItem (Join-Path $kok 'target') -Filter '*.jar' | Where-Object { $_.Name -notlike '*.original' } | Select-Object -First 1
Copy-Item $jar.FullName (Join-Path $cikti 'ustam-nerede.jar') -Force

Write-Host "Hazır: $cikti\ustam-nerede.jar  -> Elastic Beanstalk'a bu dosyayı yükleyin."
