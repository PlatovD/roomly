# Roomly — контекст для AI-ассистента

Roomly — учебное приложение для бронирования переговорных комнат.

## Стек

- Java 21, DI-контейнер Svarog (`@AutoCreate`, `@AutoInject`).
- Embedded Tomcat 10.1, Jakarta Servlet.
- PostgreSQL 16, JDBC + pgjdbc, HikariCP.
- ORM самописный: `StorageEngine`, `PostgresStorageEngine`, `ReflectionEntityMapper`.
- React 19 + Vite, nginx раздаёт статику и проксирует `/api` на приложение.
- Docker Compose + Ansible, профили `cli-memory`, `cli-postgres`, `web-postgres`.

## Домен

- `User`: id (UUID), fullName, email, department.
- `Room`: id, name, capacity (int > 0), floor.
- `Equipment`: id, name, inventoryNumber, roomId (nullable), status (`WORKING`, `BROKEN`, `MAINTENANCE`).
- `Booking`: id, roomId, userId, title, startTime, endTime, status (`ACTIVE`, `CANCELLED`).

## API

Базовый путь: `/api/v1`. Формат ответа:

```json
{"success": true, "data": ...}
```

Ошибка:

```json
{"success": false, "error": {"code": "VALIDATION_ERROR", "message": "..."}}
```

Основные HTTP-статусы: 200, 201, 204, 400, 404, 405, 409, 500.
Даты — ISO-8601 (`2026-12-20T10:00:00`), идентификаторы — UUID.

### Пользователи

- `GET /api/v1/users` — список.
- `POST /api/v1/users` — создать: `{"fullName":"Иван","email":"ivan@example.com","department":"IT"}`.
- `GET /api/v1/users/{id}` — получить.
- `PUT /api/v1/users/{id}` — обновить теми же полями.
- `DELETE /api/v1/users/{id}` — удалить.

### Комнаты

- `GET /api/v1/rooms`.
- `POST /api/v1/rooms`: `{"name":"A101","capacity":8,"floor":1}`.
- `GET /api/v1/rooms/{id}`.
- `PUT /api/v1/rooms/{id}`.
- `DELETE /api/v1/rooms/{id}`.

### Оборудование

- `GET /api/v1/equipment`.
- `POST /api/v1/equipment`: `{"name":"Проектор","inventoryNumber":"INV-001","roomId":"<uuid|null>","status":"WORKING"}`.
- `GET /api/v1/equipment/by-room/{roomId}`.
- `POST /api/v1/equipment/{id}/assign`: `{"roomId":"<uuid|null>"}`.
- `DELETE /api/v1/equipment/{id}`.

### Брони

- `GET /api/v1/bookings`.
- `POST /api/v1/bookings`: `{"roomId":"<uuid>","userId":"<uuid>","title":"Спринт","startTime":"2026-12-20T10:00:00","endTime":"2026-12-20T11:00:00"}`.
- `GET /api/v1/bookings/schedule?roomId=<uuid>` — расписание комнаты.
- `PUT /api/v1/bookings/{id}` — перенести: `{"startTime":"...","endTime":"..."}`.
- `POST /api/v1/bookings/{id}/cancel` — отменить.
- `DELETE /api/v1/bookings/{id}` — удалить.

### Служебное

- `GET /health` — проверка живости.
- `GET /api/v1/openapi.yaml` — OpenAPI.
- `GET /docs` — Swagger UI.

## Правила

- Бронь активна только со статусом `ACTIVE`.
- Нельзя создать/перенести бронь с пересечением по времени в одной комнате — вернётся 409 `BOOKING_CONFLICT`.
- Начало должно быть строго раньше конца.
- Нельзя переносить отменённую бронь.
- При создании брони комната и пользователь должны существовать.
- Email пользователя валидируется, повтор email запрещён.
- Вместимость комнаты больше 0.

## Запуск и инфраструктура

- `make up PROFILE=web-postgres` — поднять web-стек (UI на 8080).
- `make build PROFILE=web-postgres` — собрать образы.
- `make down PROFILE=web-postgres` — остановить.
- `make migrate`, `make migrate-status`, `make migrate-down VERSION=N` — миграции.
- `make dump-export`, `make dump-import FILE=...`, `make demo-load` — дампы данных.
- `make front-dev` — Vite для локальной разработки.
- Swagger: `/docs`, OpenAPI: `/api/v1/openapi.yaml`.

## Frontend

Вкладки: «Комнаты», «Пользователи», «Оборудование», «Брони», «Расписание», «AI».
«Расписание» показывает таймлайн броней выбранной комнаты по дням.
Активная вкладка сохраняется в `localStorage`.
