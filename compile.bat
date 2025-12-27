@echo off
if not exist "bin" mkdir bin
if not exist "lib" mkdir lib

echo Finding source files...
dir /s /b src\main\java\*.java > sources.txt

echo Compiling...
javac -d bin -cp "lib/*" @sources.txt

echo Copying resources...
copy src\main\resources\config.properties bin\
copy src\main\resources\database.sql bin\

echo Done.
del sources.txt
pause
