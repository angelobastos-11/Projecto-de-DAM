@echo off
REM Script para iniciar uma infraestrutura no Windows
REM Uso: start-infrastructure.bat <id> <nome> <lat> <lon> <capacidade> <premio> <porta>

cd /d %~dp0..\infrastructure-server

set ID=%1
set NOME=%2
set LAT=%3
set LON=%4
set CAP=%5
set PREMIO=%6
set PORTA=%7

echo A iniciar infraestrutura %NOME% (%ID%) na porta %PORTA%...
mvn exec:java -Dexec.mainClass="com.anunciosloc.infrastructure.InfrastructureServer" -Dexec.args="%ID% %NOME% %LAT% %LON% %CAP% %PREMIO% %PORTA%"

pause