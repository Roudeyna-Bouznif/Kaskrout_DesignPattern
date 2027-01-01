@echo off
rem ============================================================
rem  Cherche un JDK (javac.exe) sur ce PC et met son dossier
rem  "bin" dans la variable JDK_BIN. Rien n'est modifie sur le PC.
rem ============================================================
set "JDK_BIN="

rem 1) JDK installes dans C:\Program Files\Java (ex : jdk-21)
for /d %%D in ("%ProgramFiles%\Java\jdk-2*" "%ProgramFiles%\Java\jdk-17*" "%ProgramFiles%\Java\jdk*") do (
  if not defined JDK_BIN if exist "%%~D\bin\javac.exe" set "JDK_BIN=%%~D\bin"
)

rem 2) Variable JAVA_HOME
if not defined JDK_BIN if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"

rem 3) Autres emplacements courants : Adoptium, Microsoft, Zulu, Android Studio, IntelliJ, .jdks
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Microsoft\jdk*" "%ProgramFiles%\Zulu\zulu*" "%ProgramFiles%\Android\Android Studio" "%ProgramFiles%\JetBrains\*" "%USERPROFILE%\.jdks\*") do (
  if not defined JDK_BIN if exist "%%~D\bin\javac.exe" set "JDK_BIN=%%~D\bin"
  if not defined JDK_BIN if exist "%%~D\jbr\bin\javac.exe" set "JDK_BIN=%%~D\jbr\bin"
)

rem 4) En dernier : javac deja dans le PATH
if not defined JDK_BIN (
  for /f "delims=" %%P in ('where javac 2^>nul') do if not defined JDK_BIN set "JDK_BIN=%%~dpP."
)

if not defined JDK_BIN (
  echo.
  echo  [X] Aucun JDK trouve sur ce PC.
  echo      Installe le JDK 21 : https://adoptium.net  puis relance.
  echo.
  pause
  exit /b 1
)
echo JDK utilise : %JDK_BIN%
exit /b 0
