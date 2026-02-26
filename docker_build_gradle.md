# Сборка и запуск Docker образа для Customer Control (Gradle)

## 1. Сборка JAR

Сначала соберите JAR-файл приложения с помощью Gradle:

```bash
gradle build
```

После сборки JAR файл появится в:

```
build/libs/customer-control-0.0.1-SNAPSHOT.jar
```

## 2. Сборка Docker образа

Используйте `docker build` для создания образа:

```bash
docker build -t customer-control:0.0.1 .
```

> `-t customer-control:0.0.1` — это тег образа (имя и версия).

## 3. Запуск контейнера с переменными окружения

Перед запуском контейнера передайте переменные среды:

```bash
docker run -d \
  -e JDBC_URL=jdbc:postgresql://localhost:5432/postgres \
  -e JDBC_USERNAME=postgres \
  -e JDBC_PASSWORD=root \
  -e BOT_TOKEN=<ваш_токен> \
  -e BOT_USERNAME=<имя_бота> \
  --name customer-control \
  customer-control:0.0.1
```

- `-d` — запуск в фоне  
- `-e` — передача переменной среды  
- `--name` — имя контейнера  

## 4. Проверка логов

```bash
docker logs -f customer-control
```

## 5. Остановка контейнера

```bash
docker stop customer-control
docker rm customer-control
```

