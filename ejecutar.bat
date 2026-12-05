@echo off
setlocal
cd /d "%~dp0"

if not exist "target\nalam-petshop.jar" (
    echo No se encontro el JAR. Compilando el proyecto...
    call mvn clean package
    if errorlevel 1 (
        echo.
        echo Error al compilar. Verifica que tengas Java 21 y Maven instalados.
        pause
        exit /b 1
    )
)

echo Iniciando Nalam Pet Shop...
java -jar "target\nalam-petshop.jar"

if errorlevel 1 (
    echo.
    echo La aplicacion termino con un error.
    pause
)

endlocal
