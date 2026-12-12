# Roomly

Платформа координации времени и рабочего пространства. Сервис помогает людям находить свободные точки пересечения в
плотном рабочем потоке, снимая трение при организации совместной работы.

## Инструкция по запуску

### 1. Установка необходимых для сборки зависимостей

Для локальной сборки и запуска проекта требуются **JDK 21**, **Git** и **Docker** (с плагином Docker Compose), а также **Ansible** и **Make** для генерации инфраструктурных профилей:

```shell
sudo apt update
sudo apt install -y openjdk-21-jdk git make ansible docker.io docker-compose-v2
```

### 2. Настройка переменных окружения

Скопируйте шаблон переменных окружения в корне проекта (это не обязательный пункт, если вы это не сделаете, то это
сделает за вас makefile):

```shell
cp .env.example .env
```

Переменные `POSTGRES_DB`, `POSTGRES_USER` и `POSTGRES_PASSWORD` используются профилями с PostgreSQL и подставляются
в сгенерированный `docker-compose.yml`.

### 3. Профили инфраструктуры

Конфигурация Docker Compose генерируется через Ansible (`ansible/compose-build.yml`), профили лежат в `ansible/vars`:

* `cli-memory` — CLI-приложение с хранением в оперативной памяти (по умолчанию);
* `cli-postgres` — CLI-приложение с хранением в PostgreSQL;
* `web-postgres` — web-приложение с хранением в PostgreSQL.

### 4. Запуск через Docker

Сгенерируйте конфигурацию под нужный профиль и запустите стек (PostgreSQL, приложение и Dozzle поднимаются через
Ansible):

```shell
# Генерация docker-compose.yml и сборка образов
make build PROFILE=cli-postgres

# Генерация и запуск сервисов
make up PROFILE=cli-postgres

# Статус и логи
make ps
make logs 

# Остановка
make down 
```

Интерактивный запуск CLI-приложения в контейнере:

```shell
make cli PROFILE=cli-postgres
```

Для памяти (`make cli` без `PROFILE`) используется профиль `cli-memory`. При старте приложение с PostgreSQL
применяет недостающие миграции БД.

### 5. Миграции БД

Миграции лежат в `app/src/main/resources/db/migration`. Для каждой версии используются два файла: `V<версия>__<описание>.sql`
— применение, `U<версия>__<описание>.sql` — откат. Применённые версии хранятся в таблице `schema_migrations`.

```shell
# Применить все недостающие миграции
make migrate PROFILE=cli-postgres

# Посмотреть применённые и ожидающие миграции
make migrate-status PROFILE=cli-postgres

# Откатить миграции до версии 1 (миграция 2 будет откачена)
make migrate-down PROFILE=cli-postgres VERSION=1

# Полный откат
make migrate-down PROFILE=cli-postgres VERSION=0
```

При запуске приложения с `STORAGE_TYPE=postgres` недостающие миграции применяются автоматически, поэтому отдельный
шаг для локального запуска не нужен.

### 6. Локальный запуск без Docker (через Gradle)

Перейдите в директорию `app` и запустите приложение напрямую:

```shell
cd app
./gradlew run -q --console=plain
```

Для запуска с PostgreSQL передайте переменные окружения:

```shell
STORAGE_TYPE=postgres DB_HOST=localhost DB_PORT=5432 DB_NAME=app_db DB_USER=app_user DB_PASSWORD=change_me \
  ./gradlew run -q --console=plain
```

### 7. Доступные команды в CLI

После запуска в приглашении `roomly>` доступны следующие маршруты (параметры можно передавать сразу в виде `key=value`
или вводить пошагово с выбором по номеру из списка):

* `help` — список всех доступных маршрутов
* `rooms/create`, `rooms/list`, `rooms/get`, `rooms/update`, `rooms/delete` — управление переговорными комнатами
* `users/create`, `users/list`, `users/get`, `users/update`, `users/delete` — управление пользователями
* `equipment/create`, `equipment/list`, `equipment/by-room`, `equipment/assign`, `equipment/delete` — учет оборудования
* `bookings/create`, `bookings/list`, `bookings/schedule`, `bookings/reschedule`, `bookings/cancel`, `bookings/delete` —
  бронирование комнат и расписание
* `exit` — выход из приложения
