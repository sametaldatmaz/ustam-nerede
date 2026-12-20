@echo off
rem Ustam Nerede - backend (8081) ve web sitesini (8080) baslatir.
rem Cift tiklamak yeterli. Durdurmak icin acilan iki pencereyi kapatin.
cd /d "%~dp0"

echo Backend baslatiliyor (port 8081)...
start "Ustam Nerede - Backend" cmd /k "mvnw.cmd spring-boot:run"

echo Web sitesi baslatiliyor (port 8080)...
start "Ustam Nerede - Web" cmd /k "npm --prefix web run serve"

echo Site ve backend hazir olana kadar bekleniyor...
powershell -NoProfile -Command "$ok=$false; for($i=0;$i -lt 120;$i++){ try { Invoke-WebRequest -UseBasicParsing http://localhost:8080 -TimeoutSec 2 | Out-Null; Invoke-WebRequest -UseBasicParsing http://localhost:8081/api/categories -TimeoutSec 2 | Out-Null; $ok=$true; break } catch { Start-Sleep 1 } }; if(-not $ok){ exit 1 }"
if errorlevel 1 (
  echo Baslatma 2 dakika icinde tamamlanmadi. Acilan pencerelerdeki hatalara bakin.
  pause
  exit /b 1
)

start "" http://localhost:8080
echo Hazir: http://localhost:8080
timeout /t 3 >nul
