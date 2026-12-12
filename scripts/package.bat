@echo off
rem Builds both executable JARs and gathers them, with their settings files, in the artifacts folder.
cd /d "%~dp0.."
where mvn >nul 2>nul
if errorlevel 1 (
  echo mvn was not found on PATH. Run scripts\check-environment.bat first.
  exit /b 1
)
call mvn clean package
if errorlevel 1 exit /b 1
if not exist artifacts mkdir artifacts
copy /y TCPServer\target\TCPServer.jar artifacts\ >nul
copy /y TCPClient\target\TCPClient.jar artifacts\ >nul
copy /y TCPServer\src\main\resources\server.properties artifacts\ >nul
copy /y TCPClient\src\main\resources\client.properties artifacts\ >nul
echo.
echo Done. Run from the artifacts folder:
echo   java -jar TCPServer.jar
echo   java -jar TCPClient.jar localhost 3000
