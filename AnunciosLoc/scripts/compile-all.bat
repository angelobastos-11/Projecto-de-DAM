@echo off
REM Compilar todo o projeto no Windows

echo ========================================
echo A compilar o projeto AnunciosLoc...
echo ========================================

cd /d %~dp0..

echo.
echo [1/4] Limpando builds anteriores...
mvn clean

echo.
echo [2/4] Compilando modulo common...
cd common
mvn clean install
if %errorlevel% neq 0 goto error

echo.
echo [3/4] Compilando modulo infrastructure-server...
cd ..\infrastructure-server
mvn clean install
if %errorlevel% neq 0 goto error

echo.
echo [4/4] Compilando modulo integration-tests...
cd ..\integration-tests
mvn clean install
if %errorlevel% neq 0 goto error

echo.
echo ========================================
echo Compilacao concluida com sucesso!
echo ========================================
cd /d %~dp0..
goto end

:error
echo.
echo ========================================
echo ERRO na compilacao!
echo ========================================
exit /b 1

:end
pause