@echo off
cd /d "%~dp0\.."
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java test\*.java > out\sources.txt
javac -d out @out\sources.txt && echo Build OK
