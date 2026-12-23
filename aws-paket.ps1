$ErrorActionPreference = 'Stop'
$kok = $PSScriptRoot

Write-Host '1/2 Proje jar derleniyor (testler atlanır)...'
Push-Location $kok
try {
    & .\mvnw.cmd -q -B -DskipTests clean package
    if ($LASTEXITCODE -ne 0) { throw 'maven derlemesi başarısız' }
} finally { Pop-Location }

Write-Host '2/2 Paket kopyalanıyor...'
$cikti = Join-Path $kok 'aws'
New-Item -ItemType Directory -Force $cikti | Out-Null
$jar = Get-ChildItem (Join-Path $kok 'target') -Filter '*.jar' | Where-Object { $_.Name -notlike '*.original' } | Select-Object -First 1
Copy-Item $jar.FullName (Join-Path $cikti 'ustam-nerede.jar') -Force

Write-Host "Hazır: $cikti\ustam-nerede.jar  -> Elastic Beanstalk'a bu dosyayı yükleyin."
