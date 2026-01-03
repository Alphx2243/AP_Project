@echo off
setlocal enabledelayedexpansion
echo Setting up IIIT-Delhi ERP Databases...

REM --- Edit these if your MySQL settings are different ---
set MYSQL_USER=root
set MYSQL_PASS=root

echo Creating Schemas...
mysql -u %MYSQL_USER% -p%MYSQL_PASS% < sql\auth_schema.sql
mysql -u %MYSQL_USER% -p%MYSQL_PASS% < sql\erp_schema.sql

set "MVN_EXE=mvn"
where %MVN_EXE% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven not found in PATH. Searching for IntelliJ bundled Maven...
    set "FOUND_MVN="
    
    for /d %%i in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do (
        if exist "%%i\plugins\maven\lib\maven3\bin\mvn.cmd" (
            set "FOUND_MVN=%%i\plugins\maven\lib\maven3\bin\mvn.cmd"
        )
    )
    
    if defined FOUND_MVN (
        set "MVN_EXE=!FOUND_MVN!"
        echo Found Maven at: "!MVN_EXE!"
    ) else (
        echo error: Maven 'mvn' was not found in PATH and no bundled Maven detected.
        echo please install Maven or add its bin folder to your PATH.
        pause
        exit /b 1
    )
)

echo Seeding Initial Users...
call "!MVN_EXE!" exec:java -Dexec.mainClass="edu.univ.erp.seed.SeedUsers"

echo Database setup complete.
pause
