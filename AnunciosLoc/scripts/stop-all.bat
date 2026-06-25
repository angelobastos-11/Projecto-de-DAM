@echo off
REM Fecha todas as janelas de infraestruturas abertas

echo A fechar todas as infraestruturas...

taskkill /FI "WINDOWTITLE eq Infra1*" /F 2>nul
taskkill /FI "WINDOWTITLE eq Infra2*" /F 2>nul
taskkill /FI "WINDOWTITLE eq Infra3*" /F 2>nul

echo Todas as infraestruturas foram fechadas.
pause