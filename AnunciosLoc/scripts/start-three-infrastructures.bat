@echo off
REM Inicia 3 infraestruturas para teste no Windows

echo A iniciar 3 infraestruturas...

start "Infra1 - Largo Independencia" cmd /c "cd /d %~dp0..\infrastructure-server && mvn exec:java -Dexec.mainClass=com.anunciosloc.infrastructure.InfrastructureServer -Dexec.args="infra1 LargoIndependencia -8.8383 13.2344 100 5 8081""

timeout /t 2 /nobreak > nul

start "Infra2 - Belas Shopping" cmd /c "cd /d %~dp0..\infrastructure-server && mvn exec:java -Dexec.mainClass=com.anunciosloc.infrastructure.InfrastructureServer -Dexec.args="infra2 BelasShopping -8.9778 13.1822 200 10 8082""

timeout /t 2 /nobreak > nul

start "Infra3 - Camama" cmd /c "cd /d %~dp0..\infrastructure-server && mvn exec:java -Dexec.mainClass=com.anunciosloc.infrastructure.InfrastructureServer -Dexec.args="infra3 Camama -8.9247 13.1975 150 7 8083""

echo 3 infraestruturas iniciadas nas portas 8081, 8082, 8083
echo.
echo Para parar cada uma, feche as janelas do CMD ou pressione Ctrl+C
pause