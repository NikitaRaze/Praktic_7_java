@echo off
setlocal
cd /d "%~dp0"
if exist local.cmd call local.cmd
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
call mvnw.cmd javafx:run
if errorlevel 1 pause
