@echo off
REM Executar testes de integracao

echo ========================================
echo A executar testes de integracao...
echo ========================================

cd /d %~dp0..\integration-tests

mvn test

echo.
echo ========================================
echo Testes concluidos
echo ========================================
pause