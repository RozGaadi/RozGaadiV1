@echo off
:: RozGaadi Environment Setup Script (Windows)

echo Checking Java Runtime...

where java >nul 2>nul
if %errorlevel% == 0 (
    echo Java found in PATH.
    if "%JAVA_HOME%"=="" (
        for /f "delims=" %%I in ('where java') do (
            set "JAVA_BIN=%%~dpI"
            set "JAVA_HOME=%%JAVA_BIN:~0,-1%%.."
            goto :java_home_set
        )
        :java_home_set
        echo Using JAVA_HOME: %JAVA_HOME%
    ) else (
        echo JAVA_HOME already set to: %JAVA_HOME%
    )
) else (
    echo Java not found. Searching for Android Studio JDK...
    if exist "C:\Program Files\Android\Android Studio\jbr" (
        set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
        echo Found Android Studio JDK at: %JAVA_HOME%
    ) else (
        echo Please install JDK 17 and set JAVA_HOME.
    )
)

echo Checking Android SDK...
if "%ANDROID_HOME%"=="" (
    if exist "%LOCALAPPDATA%\Android\Sdk" (
        set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
        echo Found Android SDK at: %ANDROID_HOME%
    ) else (
        echo ⚠️ ANDROID_HOME is not set and default Android SDK location was not found.
    )
)

echo Setup complete for this terminal session.
