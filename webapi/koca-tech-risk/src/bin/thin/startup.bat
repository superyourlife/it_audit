@echo off

setlocal
echo ------------------------KOCA Bootapp------------------------
cd ..\
set "CURRENT_DIR=%cd%"
set "CONF_DIR=%CURRENT_DIR%/conf"
set "LIB_DIR=%CURRENT_DIR%/lib"
set "ARGS=%*"
set "APP_NAME=koca-tech-risk"
set "BOOTAPP_JAR="
set "BOOTAPP_COUNT=0"
echo "Current Dir:%CURRENT_DIR%"
echo "Config Dir:%CONF_DIR%"
for /f "delims=" %%A in ('dir /b /a-d "%LIB_DIR%\*-bootapp.jar" 2^>nul') do (
    set /a BOOTAPP_COUNT+=1
    set "BOOTAPP_JAR=%LIB_DIR%\%%A"
)
if "%BOOTAPP_COUNT%"=="0" goto bootapp_not_found
if not "%BOOTAPP_COUNT%"=="1" goto bootapp_not_unique
goto checkconfig

:bootapp_not_found
echo Start failed: no *-bootapp.jar found in %LIB_DIR%.
exit /b 1

:bootapp_not_unique
echo Start failed: expected exactly one *-bootapp.jar in %LIB_DIR%, found %BOOTAPP_COUNT%.
dir /b /a-d "%LIB_DIR%\*-bootapp.jar" 2^>nul
exit /b 1

:checkconfig
if exist "%CONF_DIR%\application.yml" goto gostart
if exist "%CONF_DIR%\bootstrap.yml" goto gostart
echo Configuration folder or files is not exist.Startup failed!
pause
exit

:gostart
title %APP_NAME%
echo Startup Args:%ARGS%
echo CONF_DIR:%CONF_DIR%
set STARTUP=java -server -Dspring.config.location="%CONF_DIR%/" -Dkoca.config.location="config" -Dlogging.config="%CONF_DIR%/logback-spring.xml" -Dspring.banner.location="file:%CONF_DIR%/banner.txt" -Duser.timezone=GMT+08 -Dthin.lib.path="%LIB_DIR%" -jar "%BOOTAPP_JAR%" %ARGS%
echo %STARTUP%
@echo/
@echo/
echo KOCA Bootapp starting......
%STARTUP%
pause
exit
:end
