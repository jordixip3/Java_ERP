@echo off
if not exist "bin" (
    echo Please run compile.bat first!
    pause
    exit /b
)

echo Starting ERP System...
java -cp "bin;lib/*" com.antigravity.erp.Main
pause
