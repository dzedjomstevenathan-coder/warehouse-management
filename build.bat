@echo off
setlocal enabledelayedexpansion
REM Compiles all the code and creates warehouse.jar (works even if the folder path has spaces)
if exist build rmdir /s /q build
if exist warehouse.jar del warehouse.jar
if exist sources.txt del sources.txt
mkdir build
for /r src %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> sources.txt
)
javac -cp lib/sqlite-jdbc.jar -d build @sources.txt
if errorlevel 1 (
    echo Compilation failed. Read the errors above.
    del sources.txt
    exit /b 1
)
del sources.txt
jar cfm warehouse.jar MANIFEST.MF -C build .
echo Build finished: warehouse.jar
