@echo off
rem Compile tout le projet dans le dossier "out" (appele par les lanceurs)
call "%~dp0trouver-java.bat" || exit /b 1
cd /d "%~dp0"
echo Compilation...
if exist out rmdir /s /q out
"%JDK_BIN%\javac.exe" -encoding UTF-8 -d out -sourcepath src src\com\kaskrout\Main.java src\com\kaskrout\web\ServeurWeb.java
if errorlevel 1 (
  echo.
  echo  [X] Erreur de compilation : envoie une capture de cette fenetre.
  pause
  exit /b 1
)
echo Compilation reussie.
exit /b 0
