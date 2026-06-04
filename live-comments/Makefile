# live-comments — build, Docker, and local dev against containerized Postgres
#
# Examples:
#   make build                    # clean + package (runs tests)
#   make build MVN_FLAGS=-DskipTests
#   make docker-deploy            # build image + start app + Postgres (full stack)
#   make local-dev                # Postgres in Docker, Spring Boot on host (uses localhost:5432)

.PHONY: help clean build docker-build docker-deploy docker-down db-up db-down run-local local-dev

SHELL := /bin/bash
COMPOSE := docker compose
IMAGE ?= live-comments:latest
# Extra flags for mvn, e.g. make build MVN_FLAGS=-DskipTests
MVN_FLAGS ?=

.DEFAULT_GOAL := help

help:
	@echo "live-comments"
	@echo ""
	@echo "Java (Maven)"
	@echo "  clean         - mvn clean"
	@echo "  build         - mvn clean package (tests on; use MVN_FLAGS=-DskipTests to skip)"
	@echo ""
	@echo "Docker — full stack (Postgres + app container)"
	@echo "  docker-build  - docker build image ($(IMAGE))"
	@echo "  docker-deploy - compose build + up (detached)"
	@echo "  docker-down   - compose down (stop app + db containers)"
	@echo ""
	@echo "Docker Postgres only + app on host (matches application.yml localhost:5432)"
	@echo "  db-up         - start only the db service"
	@echo "  db-down       - stop only the db service"
	@echo "  run-local     - mvn spring-boot:run (expects Postgres reachable)"
	@echo "  local-dev     - db-up, then spring-boot:run on host"

clean:
	mvn clean

build:
	mvn clean package $(MVN_FLAGS)

docker-build:
	docker build -t $(IMAGE) .

docker-deploy:
	$(COMPOSE) up -d --build

docker-down:
	$(COMPOSE) down

db-up:
	$(COMPOSE) up -d db

db-down:
	$(COMPOSE) stop db

run-local:
	mvn spring-boot:run $(MVN_FLAGS)

local-dev: db-up
	@echo "Waiting for Postgres..."
	@i=1; while [ $$i -le 60 ]; do \
		$(COMPOSE) exec -T db pg_isready -U comments -d comments >/dev/null 2>&1 && break; \
		sleep 1; \
		i=$$((i+1)); \
	done
	mvn spring-boot:run $(MVN_FLAGS)
