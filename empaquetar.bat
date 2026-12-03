@echo off
REM Genera el ejecutable de SIGE (Fase 9 de la rubrica).
REM   empaquetar.bat            -> JAR ejecutable + carpeta portable (jpackage app-image)
REM   empaquetar.bat exe        -> ademas, instalador .exe (requiere WiX Toolset 3.x o 4+)
REM Requisitos: JDK 25 (con jpackage) y Maven en el PATH.
REM El ejecutable NO lleva credenciales: la primera vez que se abre en un equipo, un asistente pide los
REM datos de conexion y los guarda en %APPDATA%\SIGE\config.properties (fuera del programa).
setlocal
cd /d "%~dp0"
set VERSION=1.0.0

echo == 1/3 Compilando y creando el JAR ejecutable ==
call mvn -B -q clean package -DskipTests
if errorlevel 1 ( echo [ERROR] Fallo Maven & exit /b 1 )

echo == Verificando que el JAR incluya todas las mejoras ==
jar tf target\sige-%VERSION%.jar > target\contenido-jar.txt
for %%F in (sql/migraciones.txt sql/fase_planes_servicio.sql sql/aula_virtual.sql com/unev/sige/data/MigracionesBD.class com/unev/sige/data/ScriptSql.class com/unev/sige/web/CompresionWeb.class com/unev/sige/controller/ConfiguracionInicialDialog.class com/unev/sige/model/ReglasPorRol.class com/unev/sige/model/CatalogoMejorasRol.class com/unev/sige/model/CalculadorNotaNecesaria.class com/unev/sige/model/CalculadorCuadroHonor.class com/unev/sige/model/ValidadorChoqueHorario.class com/unev/sige/model/ValidadorPromocionEstudiante.class com/unev/sige/model/ConversorNotas.class com/unev/sige/web/AccesoQr.class com/unev/sige/web/PlanesWeb.class com/unev/sige/web/InfoVersion.class com/unev/sige/web/RobotsTxt.class com/unev/sige/model/CitasBiblicas.class com/unev/sige/web/CitasBiblicasWeb.class com/unev/sige/controller/CitaEmergente.class com/unev/sige/model/AsistenteVirtual.class com/unev/sige/web/AsistenteWeb.class com/unev/sige/controller/AsistenteDialogo.class) do (
  findstr /c:"%%F" target\contenido-jar.txt >nul
  if errorlevel 1 ( echo [ERROR] Falta en el JAR: %%F & exit /b 1 )
)

echo == 2/3 Preparando carpeta de entrega ==
if exist target\entrega rmdir /s /q target\entrega
mkdir target\entrega
copy /y target\sige-%VERSION%.jar target\entrega\sige.jar >nul

echo == 3/3 Creando ejecutable con jpackage ==
if exist target\dist rmdir /s /q target\dist
jpackage --type app-image --name SIGE --app-version %VERSION% --vendor "UNEV" ^
  --input target\entrega --main-jar sige.jar --main-class com.unev.sige.app.Launcher ^
  --icon recursos\sige.ico --java-options "-Xmx512m" --dest target\dist
if errorlevel 1 ( echo [ERROR] Fallo jpackage app-image & exit /b 1 )

if /i "%1"=="exe" (
  jpackage --type exe --name SIGE --app-version %VERSION% --vendor "UNEV" ^
    --input target\entrega --main-jar sige.jar --main-class com.unev.sige.app.Launcher ^
    --icon recursos\sige.ico --java-options "-Xmx512m" --win-menu --win-shortcut --win-dir-chooser --dest target\dist
  if errorlevel 1 ( echo [ERROR] Fallo el instalador. Instala WiX Toolset y reintenta & exit /b 1 )
)

echo.
echo Listo:
echo   JAR ejecutable : target\entrega\sige.jar  ^(sin credenciales; el asistente las pide al abrir^)
echo   App portable   : target\dist\SIGE\SIGE.exe
if /i "%1"=="exe" echo   Instalador     : target\dist\SIGE-%VERSION%.exe
endlocal
