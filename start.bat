@echo off
setlocal EnableDelayedExpansion


echo Запуск Docker Compose...
docker-compose up -d
if errorlevel 1 (
    echo Ошибка запуска docker-compose
    exit /b 1
)

echo Запуск Spring Boot приложения...
java -jar target/app.jar

endlocal
pause
