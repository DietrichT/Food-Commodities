@echo off
rem Run from Starsector\mods\Food Commodities with a JDK 17 on PATH.
setlocal DisableDelayedExpansion
cd /d "%~dp0" || exit /b 1

set "API=..\..\starsector-core\starfarer.api.jar"
set "LOG4J=..\..\starsector-core\log4j-1.2.9.jar"
if not exist "%API%" goto :missing
if not exist "%LOG4J%" goto :missing

rem Package a fresh directory so deleted classes never enter the JAR.
if exist out\classes rmdir /s /q out\classes
mkdir out\classes || goto :error
if not exist jars mkdir jars || goto :error

rem javac treats backslashes inside quoted argument-file entries as escapes.
(for /r "%CD%\src" %%F in (*.java) do (
    set "source=%%~fF"
    setlocal EnableDelayedExpansion
    echo "!source:\=/!"
    endlocal
)) > out\sources.txt
if errorlevel 1 goto :error

javac -encoding UTF-8 --release 17 -cp "%API%;%LOG4J%" -d out\classes @out\sources.txt
if errorlevel 1 goto :error
jar cf out\FoodCommodities.jar -C out\classes .
if errorlevel 1 goto :error
move /y out\FoodCommodities.jar jars\FoodCommodities.jar >nul
if errorlevel 1 goto :error

echo Built jars\FoodCommodities.jar
exit /b 0

:missing
echo Missing game libraries. Check "%API%" and "%LOG4J%".
:error
echo BUILD FAILED
exit /b 1
