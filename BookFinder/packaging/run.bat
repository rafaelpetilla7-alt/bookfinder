@echo off
rem Starts BookFinder. Needs Java 17 or newer (see README-RUN.txt).
cd /d "%~dp0app"
java -jar BookFinder.jar %*
if errorlevel 1 (
  echo.
  echo BookFinder could not start. Is Java 17 or newer installed? See README-RUN.txt
  pause
)
