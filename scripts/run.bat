@echo off
cd /d "%~dp0\.."
if not exist out call scripts\build.bat
java -cp out com.university.Main %*
