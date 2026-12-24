# Система управления контентом для медиапортала

Бэкенд CMS для статей, видео и подкастов: REST API на Spring Boot, данные в PostgreSQL, миграции Flyway.
Из дополнительных заданий выполнен вариант **Redis**: рейтинг популярного контента и кеширование.

**Стек:** Java 21, Spring Boot 3.5 (Web, Validation, Data JPA, Data Redis, Cache), PostgreSQL 16, Redis 7,
Flyway, springdoc-openapi, JUnit 5, Mockito, Testcontainers, Docker Compose.

## Требования к окружению

- Docker с плагином Docker Compose v2.
- Свободный порт 8080 (другой задаётся переменной `APP_PORT`).

Java и Maven на компьютере не нужны: приложение собирается внутри Docker.

## Запуск

```bash
docker compose up -d --build --wait
```

Команда соберёт приложение, поднимет PostgreSQL, Redis и API и дождётся готовности.
Миграции Flyway применяются автоматически при старте, в том числе на пустой базе.

| Что | Адрес |
| --- | --- |
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Проверка состояния | http://localhost:8080/actuator/health |

Запуск на другом порту:

```bash
APP_PORT=8090 docker compose up -d --build --wait
```

## Остановка

Остановить, сохранив данные:

```bash
docker compose down
```

Остановить и удалить базу данных:

```bash
docker compose down -v
```

## Эндпоинты

| Метод | Путь | Назначение | Успех |
| --- | --- | --- | --- |
| POST | `/api/articles`, `/api/videos`, `/api/podcasts` | создать | 201 + `Location` |
| GET | `/api/{тип}?page=0&size=20` | список (`size` от 1 до 100) | 200 |
| GET | `/api/{тип}/{id}` | получить (считается просмотром) | 200 |
| PUT | `/api/{тип}/{id}` | заменить целиком | 200 |
| DELETE | `/api/{тип}/{id}` | удалить | 204 |
| GET | `/api/popular?limit=10` | топ материалов за час | 200 |

`PUT` для подкаста принимает полный список эпизодов: эпизоды сопоставляются по номеру, совпавшие
обновляются, отсутствующие удаляются, новые добавляются.

## Формат ошибок

Все ошибки возвращаются в одном виде:

```json
{
  "timestamp": "2026-01-15T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Ошибка валидации",
  "path": "/api/videos",
  "fieldErrors": [
    { "field": "url", "message": "должен быть корректным http(s)-адресом" }
  ]
}
```

Коды: 400 (невалидные данные или JSON), 404, 405, 409 (конфликт данных), 415, 500,
503 (рейтинг недоступен без Redis).

## Демонстрационный сценарий

Сценарий рассчитан на чистую базу (`docker compose down -v` и повторный запуск). Идентификаторы
общие для всех типов контента, поэтому получатся значения 1, 2 и 3.

**1. Создать статью, видео и подкаст**

```bash
curl -i -X POST http://localhost:8080/api/articles -H 'Content-Type: application/json' \
  -d '{"title":"Первая статья","text":"Текст статьи","author":"Анна Иванова","publishedAt":"2026-01-15T10:00:00Z"}'
```

```bash
curl -i -X POST http://localhost:8080/api/videos -H 'Content-Type: application/json' \
  -d '{"title":"Интервью","url":"https://cdn.example.com/interview.mp4","durationSeconds":600}'
```

```bash
curl -i -X POST http://localhost:8080/api/podcasts -H 'Content-Type: application/json' \
  -d '{"title":"Разговоры о медиа","episodes":[{"number":1,"title":"Пилот","audioUrl":"https://cdn.example.com/1.mp3","durationSeconds":1800}]}'
```

**2. Посмотреть материалы и рейтинг** — видео открываем дважды, статью один раз:

```bash
curl http://localhost:8080/api/videos/2
```

```bash
curl http://localhost:8080/api/videos/2
```

```bash
curl http://localhost:8080/api/articles/1
```

```bash
curl http://localhost:8080/api/popular
```

Видео окажется на первом месте с `"views": 2`.

**3. Увидеть кеш в Redis**

```bash
docker compose exec redis redis-cli --scan --pattern 'content:*'
```

**4. Обновить статью** — запись в кеше сбрасывается, следующее чтение вернёт новые данные:

```bash
curl -X PUT http://localhost:8080/api/articles/1 -H 'Content-Type: application/json' \
  -d '{"title":"Обновлённая статья","text":"Новый текст","author":"Анна Иванова","publishedAt":"2026-01-15T10:00:00Z"}'
```

```bash
curl http://localhost:8080/api/articles/1
```

**5. Проверить ошибки** — 400 и 404:

```bash
curl -i -X POST http://localhost:8080/api/videos -H 'Content-Type: application/json' -d '{"title":"","url":"abc"}'
```

```bash
curl -i http://localhost:8080/api/articles/999
```

**6. Удалить видео** — оно пропадёт и из рейтинга:

```bash
curl -i -X DELETE http://localhost:8080/api/videos/2
```

```bash
curl http://localhost:8080/api/popular
```

## Postman

Импортируйте [postman/media-portal.postman_collection.json](postman/media-portal.postman_collection.json)
и запустите всю коллекцию по порядку (Run collection): идентификаторы созданных материалов
сохраняются в переменные автоматически, у каждого запроса есть проверка статуса.

Из командной строки (нужен Node.js):

```bash
npx newman run postman/media-portal.postman_collection.json
```

## Тесты

- модульные (`*Test`) — сервисный слой с Mockito;
- интеграционные (`*IT`) — API целиком на настоящих PostgreSQL и Redis (Testcontainers).

С установленными Java 21 и Maven (Docker должен быть запущен):

```bash
mvn verify
```

Без Java, всё внутри Docker (macOS и Windows с Docker Desktop, из корня проекта):

```bash
docker run --rm -v "$PWD":/app -v media-portal-m2:/root/.m2 -v /var/run/docker.sock:/var/run/docker.sock -e TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal -w /app maven:3.9-eclipse-temurin-21 mvn -B verify
```

На Linux к этой команде нужно добавить `--add-host=host.docker.internal:host-gateway`.

## Архитектура

```
controller  HTTP: маршруты, статусы, валидация входных DTO
service     бизнес-логика, транзакции, кеш, рейтинг
repository  Spring Data JPA
entity      JPA-сущности
dto         входные и выходные модели API
exception   единая обработка ошибок
validation  собственные ограничения (URL, уникальность номеров эпизодов)
config      кеш, OpenAPI
```

Общий CRUD вынесен в `AbstractContentService`; сервисы статей, видео и подкастов описывают только
преобразования между DTO и сущностями.

### Модель данных

```
content (id, content_type, title)
 ├── article (id → content, body, author, published_at)
 ├── video   (id → content, url, duration_seconds)
 └── podcast (id → content)
      └── podcast_episode (id, podcast_id → podcast, episode_number, title, audio_url, duration_seconds)
```

Используется наследование JPA `JOINED`: общие поля лежат в `content`, поэтому идентификатор уникален
среди всех типов и рейтинг может ссылаться на любой материал. Номер эпизода уникален внутри подкаста.

## Redis

**Рейтинг.** Просмотр увеличивает счётчик в Sorted Set текущей минуты (`ZINCRBY popular:views:<минута>`),
ключ живёт 61 минуту. Рейтинг строится как `ZUNION` последних 60 множеств, то есть окно скользящее
с точностью до минуты. Удалённые материалы убираются из всех множеств.

**Кеш.** Чтение по id помечено `@Cacheable`, обновление и удаление — `@CacheEvict`; TTL 10 минут.
Кеш очищается после фиксации транзакции. При одновременных чтении и изменении старое значение
теоретически может попасть в кеш и прожить до истечения TTL.

Если Redis недоступен, CRUD продолжает работать: ошибки кеша и подсчёта просмотров только пишутся в лог.

## Ограничения

Аутентификация и разграничение прав в задание не входят и не реализованы, поэтому порт приложения
открыт только на `127.0.0.1`.
