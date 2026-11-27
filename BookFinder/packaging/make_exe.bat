@echo off
rem Makes a double-click BookFinder.exe (with its own Java inside), so other computers need no Java.
rem Needs a JDK 17 or newer (not only a JRE) so that the jpackage tool exists.
cd /d "%~dp0"
jpackage --type app-image --name BookFinder --input app --main-jar BookFinder.jar --main-class com.bookfinder.Main --dest output
if errorlevel 1 (
  echo.
  echo jpackage failed. Install a JDK 17 or newer and try again. See README-RUN.txt
) else (
  echo.
  echo Done. Open output\BookFinder\BookFinder.exe  - copy the whole BookFinder folder to share it.
)
pause
