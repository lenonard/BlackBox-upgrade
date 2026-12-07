@echo off
setlocal
cd /d "%~dp0"
set "TASKS=:app:assembleBlackBox64Debug"
if /i "%~1"=="32" set "TASKS=:app:assembleBlackBox32Debug"
if /i "%~1"=="both" set "TASKS=:app:assembleBlackBox32Debug :app:assembleBlackBox64Debug"
if not "%~1"=="" if /i not "%~1"=="32" if /i not "%~1"=="64" if /i not "%~1"=="both" (
    echo Usage: build-local.bat [32^|64^|both]
    exit /b 2
)
echo Use JDK 17 or 21 for Gradle. JAVA_HOME=%JAVA_HOME%
if not exist local.properties (
    if not defined ANDROID_HOME if not defined ANDROID_SDK_ROOT (
        echo Open the project in Android Studio to configure the Android SDK first.
        exit /b 2
    )
)
call gradlew.bat --version
if errorlevel 1 exit /b 1
call gradlew.bat %TASKS% --stacktrace --console=plain
if errorlevel 1 exit /b 1
echo APK output: app\build\outputs\apk
endlocal
