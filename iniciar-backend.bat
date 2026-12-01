@echo off
REM Levanta los dos microservicios en ventanas separadas (necesita Maven en el PATH)
echo Iniciando ms-catalogo (8081)...
start "ms-catalogo" cmd /k "cd backend\ms-catalogo && mvn spring-boot:run"
timeout /t 20
echo Iniciando ms-gastos (8082)...
start "ms-gastos" cmd /k "cd backend\ms-gastos && mvn spring-boot:run"
