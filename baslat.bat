@echo off
cd /d "%~dp0"

echo Ustam Nerede baslatiliyor (port 8081)...
start "Ustam Nerede" cmd /k "mvnw.cmd spring-boot:run"

echo Site hazir olana kadar bekleniyor...
powershell -NoProfile -Command "$ok=$false; for($i=0;$i -lt 120;$i++){ try { Invoke-WebRequest -UseBasicParsing http://localhost:8081/api/categories -TimeoutSec 2 | Out-Null; $ok=$true; break } catch { Start-Sleep 1 } }; if(-not $ok){ exit 1 }"
if errorlevel 1 (
  echo Baslatma 2 dakika icinde tamamlanmadi. Acilan penceredeki hatalara bakin.
  pause
  exit /b 1
)

start "" http://localhost:8081
echo Hazir: http://localhost:8081
timeout /t 3 >nul
