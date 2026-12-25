# Учебная платформа

Через REST API преподаватель может собрать курс из модулей и уроков, добавить задания и проверить решения студентов. Студенты могут записываться на курсы, сдавать работы и проходить тесты.

Проект написан на Java 21 с использованием Spring Boot, Hibernate и PostgreSQL.

## Запуск через Docker Compose

В корне проекта нужен файл `.env` с паролем PostgreSQL в формате `DB_PASSWORD=пароль_базы`.

```bash
docker compose up --build -d
```

[Swagger UI](http://localhost:8080/swagger-ui.html) · [OpenAPI](http://localhost:8080/v3/api-docs)

## Запись студента на курс

При первом запуске на пустой базе приложение добавляет два курса Алексея. На «Основы Hibernate» уже записан Константин. В примере ниже можно посмотреть программу курса (ID 1), записать на него Евгения (ID 3) и проверить список студентов.

```bash
api=http://localhost:8080/api
curl -sS "$api/courses/1"
curl -sS "$api/courses/1/enrollments" \
  -H 'Content-Type: application/json' -d '{"studentId":3}'
curl -sS "$api/courses/1/students"
```

В ответе на последний запрос будут оба студента — Константин и Евгений. Если повторить запись Евгения, сервер вернёт 409.

Если в базе уже были пользователи, демоданные не добавляются. В этом случае ID можно узнать через `GET /api/users` и `GET /api/courses`.

## API и устройство проекта

В [справочнике API](docs/api.md) указаны маршруты, коды ошибок и параметры `teacherId` и `studentId`, по которым сервисы проверяют роли пользователей. В [описании модели](docs/model.md) разобраны связи между сущностями, загрузка программы курса и каскадное удаление.

## Запуск без Docker

Нужны JDK 21, Maven 3.9 и PostgreSQL. Для новой базы первые две команды выполняются с правами администратора PostgreSQL. После `read` надо ввести пароль роли `learning`.

```bash
createuser --pwprompt learning
createdb --owner=learning learning
export DB_USER=learning
export DB_URL=jdbc:postgresql://localhost:5432/learning
read -rs DB_PASSWORD
export DB_PASSWORD
mvn spring-boot:run
```

## Тестирование

```bash
mvn clean verify
```

Модульные тесты проверяют сроки сдачи, оценки и варианты ответов. Интеграционные тесты используют H2 и MockMvc. [GitHub Actions](.github/workflows/ci.yml) дополнительно проверяет запуск с PostgreSQL.
