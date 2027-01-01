@echo off
chcp 65001 > nul
title Kaskrout Express - console
cd /d "%~dp0"
call compiler.bat || exit /b 1
echo.
"%JDK_BIN%\java.exe" -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 -cp out com.kaskrout.Main
pause
