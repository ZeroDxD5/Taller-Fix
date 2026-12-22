@echo off
setlocal
cd /d "%~dp0"

echo ========================================================
echo   TallerFix PC - Compilador a ejecutable Windows (.exe)
echo ========================================================
echo.

where python >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Python 3 no esta instalado o no esta en el PATH.
    echo Descargalo desde https://www.python.org/downloads/
    pause
    exit /b 1
)

echo [1/3] Instalando dependencias desde requirements.txt...
python -m pip install --upgrade pip
python -m pip install -r requirements.txt
if errorlevel 1 (
    echo [ERROR] Fallo la instalacion de dependencias.
    pause
    exit /b 1
)

echo.
echo [2/3] Compilando TallerFixPC.exe con PyInstaller...
python -m PyInstaller --noconfirm --clean --onefile --windowed --name TallerFixPC main.py
if errorlevel 1 (
    echo [ERROR] Fallo la compilacion con PyInstaller.
    pause
    exit /b 1
)

echo.
echo [3/3] Listo! Ejecutable generado en:
echo        %~dp0dist\TallerFixPC.exe
echo.
pause
