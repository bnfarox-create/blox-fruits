@echo off
where gradle >nul 2>nul
if not exist gradlew.bat ( gradle wrapper --gradle-version 8.8 )
call gradlew.bat build
if not exist out mkdir out
copy /Y "build\libs\Blox Fruits.jar" "out\Blox Fruits.jar"
echo.
echo Hazir: out\Blox Fruits.jar  -> mods klasorune at
pause
