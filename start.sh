#!/bin/sh

echo "Запуск Docker Compose..."
docker-compose up -d
if [ $? -ne 0 ]; then
  echo "Ошибка запуска docker-compose"
  exit 1
fi

echo "Запуск Spring Boot приложения..."
java -jar target/app.jar

echo "Нажмите Enter для выхода..."
read
