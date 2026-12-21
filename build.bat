@echo off
setlocal enabledelayedexpansion
title Realistic Weather - Build

echo ============================================
echo  Realistic Weather - Lokaler Build
echo ============================================
echo.

rem --- 1. Java-Version pruefen -----------------------------------------
where java >nul 2>nul
if errorlevel 1 (
    echo [FEHLER] Keine Java-Installation gefunden ^(java nicht im PATH^).
    echo Bitte JDK 21 installieren, z.B. Temurin: https://adoptium.net/temurin/releases/?version=21
    goto :ende_fehler
)

for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION_RAW=%%v
)
set JAVA_VERSION_RAW=%JAVA_VERSION_RAW:"=%

echo Gefundene Java-Version: %JAVA_VERSION_RAW%
echo %JAVA_VERSION_RAW% | findstr /b "21" >nul
if errorlevel 1 (
    echo [WARNUNG] Es wird Java 21 erwartet, gefunden wurde %JAVA_VERSION_RAW%.
    echo Der Build wird trotzdem versucht, kann aber fehlschlagen.
    echo.
)

rem --- 2. Gradle Wrapper vs. System-Gradle pruefen ----------------------
set GRADLE_CMD=
if exist "%~dp0gradlew.bat" if exist "%~dp0gradle\wrapper\gradle-wrapper.jar" (
    set GRADLE_CMD=call "%~dp0gradlew.bat"
    echo Verwende Gradle Wrapper ^(gradlew.bat^).
) else (
    echo [HINWEIS] Gradle Wrapper ist unvollstaendig ^(gradle-wrapper.jar fehlt^).
    echo Siehe README.md, Abschnitt "Gradle Wrapper vervollstaendigen".
    where gradle >nul 2>nul
    if errorlevel 1 (
        echo [FEHLER] Weder vollstaendiger Wrapper noch system-weites "gradle" gefunden.
        goto :ende_fehler
    )
    set GRADLE_CMD=gradle
    echo Verwende system-weites Gradle als Fallback.
)

echo.
echo ============================================
echo  Starte: clean build ^(inkl. Tests^)
echo ============================================
echo.

%GRADLE_CMD% clean build --stacktrace
set BUILD_RESULT=%ERRORLEVEL%

echo.
if %BUILD_RESULT% EQU 0 (
    echo ============================================
    echo  BUILD ERFOLGREICH
    echo  JAR liegt unter: build\libs\
    echo ============================================
) else (
    echo ============================================
    echo  BUILD FEHLGESCHLAGEN ^(Exit-Code %BUILD_RESULT%^)
    echo  Siehe Ausgabe oben bzw. build\reports\tests\test\index.html
    echo ============================================
)

:ende_fehler
echo.
echo Fenster bleibt offen. Zum Schliessen eine beliebige Taste druecken.
pause >nul
