SHELL := /usr/bin/env bash

PROFILE ?= cli-memory
VARS_FILE := ansible/vars/$(PROFILE).yml
INVENTORY_FILE := ansible/inventory.ini
PLAYBOOK := ansible/compose-build.yml
GENERATED_COMPOSE := ansible/.generated/docker-compose.yml
ENV_FILE := .env
APP_DIST := app/build/install/java-app
APP_PREBUILT_DIR := app/prebuilt/java-app

.PHONY: help app-package prebuilt-check build-prebuilt up-prebuilt build up down ps logs clean cli migrate migrate-status migrate-down dump-export dump-import demo-load front-install front-build front-dev

help:
	@echo "Текущий профиль (PROFILE): $(PROFILE)"
	@echo ""
	@echo "Команды:"
	@echo "  make app-package           — собрать Java локально в app/prebuilt/java-app для VPS"
	@echo "  make build-prebuilt        — собрать образ из app/prebuilt/java-app (без Gradle)"
	@echo "  make up-prebuilt           — запустить стек из app/prebuilt/java-app (без Gradle)"
	@echo "  make build [PROFILE=...]   — сгенерировать compose и забилдить образы через Ansible"
	@echo "  make up [PROFILE=...]      — сгенерировать compose и поднять сервисы через Ansible"
	@echo "  make down [PROFILE=...]    — остановить и удалить контейнеры"
	@echo "  make ps [PROFILE=...]      — показать статус контейнеров"
	@echo "  make logs [PROFILE=...]    — смотреть логи"
	@echo "  make clean                 — удалить сгенерированные файлы Ansible"
	@echo "  make cli [PROFILE=...]     — запустить интерактивный CLI в контейнере"
	@echo "  make migrate [PROFILE=...]        — применить все миграции БД"
	@echo "  make migrate-status [PROFILE=...] — показать применённые и ожидающие миграции"
	@echo "  make migrate-down VERSION=N       — откатить миграции до версии N (0 — полный откат)"
	@echo "  make dump-export                  — сохранить данные БД в dumps/roomly-dump.sql"
	@echo "  make dump-import FILE=<file>      — загрузить данные из dumps/<file>"
	@echo "  make demo-load                    — загрузить демо-данные из dumps/demo.sql"
	@echo "  make front-install                — установить зависимости фронтенда"
	@echo "  make front-build                  — собрать фронтенд в front/dist"
	@echo "  make front-dev                    — запустить Vite dev-сервер"

$(ENV_FILE):
	@cp .env.example "$(ENV_FILE)"

app-package:
	@echo "[app] собираю installDist локально..."
	@cd app && ./gradlew installDist -x test
	@rm -rf "$(APP_PREBUILT_DIR)"
	@mkdir -p app/prebuilt
	@cp -a "$(APP_DIST)" "$(APP_PREBUILT_DIR)"
	@echo "[app] готово: $(APP_PREBUILT_DIR)"

prebuilt-check:
	@test -x "$(APP_PREBUILT_DIR)/bin/java-app" || (echo "Нет $(APP_PREBUILT_DIR). Соберите и скопируйте артефакт: make app-package" && exit 1)

build-prebuilt: prebuilt-check
	@test -f "$(VARS_FILE)" || (echo "Файл переменных не найден: $(VARS_FILE)" && exit 1)
	@ansible-playbook "$(PLAYBOOK)" -i "$(INVENTORY_FILE)" -e "@$(VARS_FILE)" -e build_images=true -e app_dockerfile=app/Dockerfile.prebuilt

up-prebuilt: prebuilt-check $(ENV_FILE)
	@test -f "$(VARS_FILE)" || (echo "Файл переменных не найден: $(VARS_FILE)" && exit 1)
	@ansible-playbook "$(PLAYBOOK)" -i "$(INVENTORY_FILE)" -e "@$(VARS_FILE)" -e build_images=true -e app_dockerfile=app/Dockerfile.prebuilt -e up_after_build=true

build:
	@test -f "$(VARS_FILE)" || (echo "Файл переменных не найден: $(VARS_FILE)" && exit 1)
	@ansible-playbook "$(PLAYBOOK)" -i "$(INVENTORY_FILE)" -e "@$(VARS_FILE)" -e build_images=true

up: $(ENV_FILE)
	@test -f "$(VARS_FILE)" || (echo "Файл переменных не найден: $(VARS_FILE)" && exit 1)
	@ansible-playbook "$(PLAYBOOK)" -i "$(INVENTORY_FILE)" -e "@$(VARS_FILE)" -e build_images=true -e up_after_build=true

down: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" && docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" down || true

ps: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" && docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" ps || true

logs: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" && docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" logs -f || true

clean:
	@rm -rf ansible/.generated

cli: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" || (echo "Сначала сгенерируйте compose: make build PROFILE=$(PROFILE)" && exit 1)
	@docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" run --rm --build app

migrate: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" || (echo "Сначала сгенерируйте compose: make build PROFILE=$(PROFILE)" && exit 1)
	@docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" run --rm -T --build app --migrate

migrate-status: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" || (echo "Сначала сгенерируйте compose: make build PROFILE=$(PROFILE)" && exit 1)
	@docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" run --rm -T --build app --migrate-status

migrate-down: $(ENV_FILE)
	@test -n "$(VERSION)" || (echo "Укажите VERSION=<номер версии>, например VERSION=0" && exit 1)
	@test -f "$(GENERATED_COMPOSE)" || (echo "Сначала сгенерируйте compose: make build PROFILE=$(PROFILE)" && exit 1)
	@docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" run --rm -T --build app --migrate-down=$(VERSION)

dump-export: $(ENV_FILE)
	@test -f "$(GENERATED_COMPOSE)" || (echo "Сначала сгенерируйте compose: make build PROFILE=$(PROFILE)" && exit 1)
	@mkdir -p dumps
	@docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" run --rm -T --build app --dump-export=/app/dumps/roomly-dump.sql

dump-import: $(ENV_FILE)
	@test -n "$(FILE)" || (echo "Укажите FILE=<файл>, например FILE=roomly-dump.sql" && exit 1)
	@test -f "dumps/$(FILE)" || (echo "Файл не найден: dumps/$(FILE)" && exit 1)
	@test -f "$(GENERATED_COMPOSE)" || (echo "Сначала сгенерируйте compose: make build PROFILE=$(PROFILE)" && exit 1)
	@docker compose --env-file "$(ENV_FILE)" -f "$(GENERATED_COMPOSE)" run --rm -T --build app --dump-import=/app/dumps/$(FILE)

demo-load:
	@$(MAKE) --no-print-directory dump-import FILE=demo.sql PROFILE=$(PROFILE)

front-install:
	@npm --prefix front ci

front-build: front-install
	@npm --prefix front run build

front-dev: front-install
	@npm --prefix front run dev
