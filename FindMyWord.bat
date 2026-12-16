@echo off
REM Lance Find My Word sans console qui traîne (javaw), si Java est installé.
setlocal
cd /d "%~dp0"

where javaw >nul 2>nul
if errorlevel 1 (
  echo Java n'est pas installe sur cet ordinateur.
  echo Telechargez-le ici : https://adoptium.net/
  echo.
  pause
  exit /b 1
)

start "" javaw -jar "%~dp0find-my-word.jar"
exit /b 0
