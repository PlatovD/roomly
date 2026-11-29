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

### 3. Запуск через Docker (рекомендуемый способ)

Сгенерируйте конфигурацию под нужный профиль (по умолчанию `cli-memory` — консольный режим с хранением в оперативной
памяти) и запустите интерактивный CLI в контейнере:

```shell
# Генерация docker-compose.yml через Ansible
make build PROFILE=cli-memory

# Интерактивный запуск CLI-приложения
make cli
```

### 4. Локальный запуск без Docker (через Gradle)

Перейдите в директорию `app` и запустите приложение напрямую:

```shell
cd app
./gradlew run -q --console=plain
```

### 5. Доступные команды в CLI

После запуска в приглашении `roomly>` доступны следующие маршруты (параметры можно передавать сразу в виде `key=value`
или вводить пошагово с выбором по номеру из списка):

* `help` — список всех доступных маршрутов
* `rooms/create`, `rooms/list`, `rooms/get`, `rooms/update`, `rooms/delete` — управление переговорными комнатами
* `users/create`, `users/list`, `users/get`, `users/update`, `users/delete` — управление пользователями
* `equipment/create`, `equipment/list`, `equipment/by-room`, `equipment/assign`, `equipment/delete` — учет оборудования
* `bookings/create`, `bookings/list`, `bookings/schedule`, `bookings/reschedule`, `bookings/cancel`, `bookings/delete` —
  бронирование комнат и расписание
* `exit` — выход из приложения
