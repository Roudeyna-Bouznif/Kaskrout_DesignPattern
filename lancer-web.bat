@echo off
chcp 65001 > nul
title Kaskrout Express - serveur web
cd /d "%~dp0"
call compiler.bat || exit /b 1
echo.
echo Le navigateur va s'ouvrir tout seul.
echo Sinon, ouvre l'adresse affichee ci-dessous (http://localhost:8765).
echo NE FERME PAS cette fenetre pendant que tu joues.
echo.
"%JDK_BIN%\java.exe" -Dstdout.encoding=UTF-8 -cp out com.kaskrout.web.ServeurWeb
pause
