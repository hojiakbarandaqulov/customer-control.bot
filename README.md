# Customer Control Bot

Spring Boot приложение для управления опросами и ботом Telegram.

## Требования

- Java 21
- Gradle
- Docker (опционально)
- PostgreSQL 14+

## Переменные окружения

Приложение использует следующие переменные среды:

### Для базы данных

| Переменная        | Описание                        | Пример                          |
|------------------|---------------------------------|--------------------------------|
| `JDBC_URL`        | URL подключения к БД             | `jdbc:postgresql://localhost:5432/postgres` |
| `JDBC_USERNAME`   | Имя пользователя БД             | `postgres`                     |
| `JDBC_PASSWORD`   | Пароль пользователя БД          | `root`                          |

### Для Telegram бота

| Переменная        | Описание                        | Пример          |
|------------------|---------------------------------|----------------|
| `BOT_TOKEN`       | Токен бота от @BotFather        | `123456:ABC-DEF` |
| `BOT_USERNAME`    | Username бота в Telegram        | `my_bot`       |

> Важно: переменные можно задавать через `.env` файл или через Docker.

## Локальный запуск

1. Соберите JAR:

```bash
./gradlew clean build
```

2. Запустите приложение:

```bash
export JDBC_URL=jdbc:postgresql://localhost:5432/postgres
export JDBC_USERNAME=postgres
export JDBC_PASSWORD=root
export BOT_TOKEN=<ваш_токен>
export BOT_USERNAME=<ваш_бот>
java -jar target/customer-control-0.0.1-SNAPSHOT.jar
```

## Запуск через Docker

1. Создайте Dockerfile (пример ниже):

```dockerfile
FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

2. Соберите Docker образ:

```bash
docker build -t customer-control:latest .
```

3. Запустите контейнер с переменными окружения:

```bash
docker run -d \
  -e JDBC_URL=jdbc:postgresql://host.docker.internal:5432/postgres \
  -e JDBC_USERNAME=postgres \
  -e JDBC_PASSWORD=root \
  -e BOT_TOKEN=<ваш_токен> \
  -e BOT_USERNAME=<ваш_бот> \
  -p 8080:8080 \
  customer-control:latest
```

## Примечания

- Spring Boot по умолчанию запускается на порту `8080`.
- JPA настроен на `ddl-auto: update`, таблицы будут создаваться автоматически.
- Все текстовые сообщения в приложении можно локализовать через настройки на узбекском (`UZ`), русском (`RU`) и английском (`EN`).

