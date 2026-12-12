@echo off
setlocal EnableDelayedExpansion
rem Checks that this computer can build and run the TCP chat project.
echo === Environment check for the TCP chat project ===
set FAIL=0

where java >nul 2>nul
if errorlevel 1 (
  echo [FAIL] java was not found on PATH
  set FAIL=1
) else (
  for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set JV=%%~v
  echo Java version: !JV!
  echo !JV! | findstr /b "21" >nul
  if errorlevel 1 (
    echo [FAIL] Java 21 is required, but !JV! was found
    set FAIL=1
  ) else (
    echo [ OK ] Java 21
  )
)

if defined JAVA_HOME (
  echo [ OK ] JAVA_HOME=%JAVA_HOME%
) else (
  echo [WARN] JAVA_HOME is not set. Maven then uses the java found on PATH.
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo [FAIL] mvn was not found on PATH. Install Maven 3.9 or newer.
  set FAIL=1
) else (
  echo Maven:
  call mvn -version
)

where git >nul 2>nul
if errorlevel 1 (
  echo [FAIL] git was not found on PATH
  set FAIL=1
) else (
  echo [ OK ] git
)

echo.
if "%FAIL%"=="0" (
  echo All checks passed. Next: mvn clean verify
) else (
  echo Some checks failed. Fix them, open a NEW terminal, and run this script again.
)
exit /b %FAIL%
