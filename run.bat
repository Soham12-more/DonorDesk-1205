@echo off
REM ==========================================================
REM  NayePankh DVMS - build ^& run (Windows)
REM  Requires only a JDK (Java 17+). No Maven/Gradle needed.
REM ==========================================================
cd /d "%~dp0"

echo [1/2] Compiling sources...
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out -cp "lib/*" @sources.txt
del sources.txt

echo [2/2] Launching NayePankh DVMS...
java -cp "out;lib/*" com.nayepankh.dvms.Main
