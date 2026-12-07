@echo off
rem ============================================================
rem  Compila as duas versoes do BanItem em target\:
rem    BanItem-3.8.jar               -> sem packetevents
rem    BanItem-3.8-packetevents.jar  -> com packetevents (dependencia opcional)
rem ============================================================
setlocal
chcp 65001 >nul
cd /d "%~dp0"

call mvn -q -DskipTests -Dmaven.javadoc.skip=true clean package || (echo Falha ao compilar a versao normal. & pause & exit /b 1)
call mvn -q -DskipTests -Dmaven.javadoc.skip=true -P packetevents package || (echo Falha ao compilar a versao packetevents. & pause & exit /b 1)

echo.
echo Compilado em %~dp0target:
dir /b "%~dp0target\BanItem-3.8*.jar" | findstr /v /i "sources original"
pause
endlocal