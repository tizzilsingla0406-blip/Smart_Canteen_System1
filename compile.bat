@echo off
setlocal
cd /d "%~dp0"
if not exist "lib\*.jar" (
  echo ERROR: MySQL Connector/J JAR not found.
  echo Copy mysql-connector-j JAR into the lib folder.
  pause
  exit /b 1
)
if not exist "out" mkdir out
if exist "sources.txt" del "sources.txt"
for /r src %%f in (*.java) do echo "%%f">>sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  pause
  exit /b 1
)
echo Compilation successful.
pause
