@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -J-Xms64m -J-Xmx256m -encoding UTF-8 -d out src\entity\*.java src\security\*.java src\repository\*.java src\control\*.java src\boundary\*.java src\Main.java src\LoginTest.java src\TableServiceTest.java
if errorlevel 1 (
    echo Loi bien dich!
    pause
    exit /b 1
)
echo Dang chay kiem thu Dang nhap va Phuc vu ban...
java -Xmx128m -cp out LoginTest
if errorlevel 1 pause
java -Xmx128m -cp out TableServiceTest
if errorlevel 1 pause
echo.
echo Dang mo ung dung Dang nhap & Quan ly Phuc vu Ban...
start "" javaw -Xmx128m -cp out Main
