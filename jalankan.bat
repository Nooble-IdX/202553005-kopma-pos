@echo off
setlocal
cd /d "%~dp0"
if not exist "lib\flatlaf-3.6.1.jar" (
    echo Jalankan dahulu: mvn dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=lib
    pause
    exit /b 1
)
if not exist "target\classes" powershell.exe -NoProfile -NonInteractive -Command "New-Item -Path 'target\classes' -ItemType Directory -Force -ErrorAction Stop | Out-Null"
if not exist "target\classes" goto gagal
javac -encoding UTF-8 --release 17 -d target\classes -cp "lib/*" -sourcepath src\main\java src\main\java\id\kopma\Main.java
if errorlevel 1 goto gagal
java -cp "target\classes;src\main\resources;lib/*" id.kopma.Main %*
if errorlevel 1 goto gagal
exit /b 0
:gagal
echo Periksa JDK 17 atau lebih baru dan isi folder lib.
pause
exit /b 1
