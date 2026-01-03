@echo off
setlocal enabledelayedexpansion
echo Starting IIIT-Delhi ERP System...

set "MVN_EXE=mvn"
where %MVN_EXE% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven not found in PATH. Searching for IntelliJ bundled Maven...
    set "FOUND_MVN="
    
    REM 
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

call "!MVN_EXE!" clean compile exec:java -Dexec.mainClass="edu.univ.erp.Main"
pause
