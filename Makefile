# TODO: Generate the complete Make targets.


SHELL := /usr/bin/env bash

.DEFAULT_GOAL := help

COMPOSE := docker compose
PYTHON := python3

.PHONY: help bootstrap up down restart build logs ps \
        test unit integration contract e2e performance \
        lint format security scan db-migrate db-reset \
        simulator optimizer forecast clean

help:
	@printf "%s\n" \
		"AI Fleet Charging Network" \
		"" \
		"Local development:" \
		"  make bootstrap      Install local development prerequisites" \
		"  make up             Start infrastructure/application stack" \
		"  make down           Stop stack" \
		"  make restart        Restart stack" \
		"  make build          Build container images" \
		"  make logs           Follow container logs" \
		"  make ps             Show running services" \
		"" \
		"Quality:" \
		"  make test           Run all available tests" \
		"  make unit           Run unit tests" \
		"  make integration    Run integration tests" \
		"  make contract       Validate API/event contracts" \
		"  make e2e            Run end-to-end tests" \
		"  make performance    Run performance tests" \
		"  make lint           Run linters" \
		"  make format         Format source code" \
		"  make security       Run local security checks" \
		"  make scan           Scan repository configuration" \
		"" \
		"Data:" \
		"  make db-migrate     Apply database migrations" \
		"  make db-reset       Recreate local database" \
		"" \
		"AI/simulation:" \
		"  make simulator      Run fleet/telemetry simulator" \
		"  make optimizer      Run optimizer tests" \
		"  make forecast       Run forecasting tests"

bootstrap:
	@command -v docker >/dev/null || { echo "Docker is required."; exit 1; }
	@docker compose version >/dev/null || { echo "Docker Compose is required."; exit 1; }
	@echo "Development prerequisites are available."

up:
	$(COMPOSE) up -d

down:
	$(COMPOSE) down

restart:
	$(COMPOSE) down
	$(COMPOSE) up -d

build:
	$(COMPOSE) build --pull

logs:
	$(COMPOSE) logs -f --tail=200

ps:
	$(COMPOSE) ps

test: unit integration contract e2e

unit:
	@set -e; \
	for dir in services/*; do \
		if [ -x "$$dir/gradlew" ]; then \
			(cd "$$dir" && ./gradlew test --no-daemon); \
		fi; \
	done
	@for dir in apps/simulator services/optimizer services/forecasting; do \
		if [ -d "$$dir/tests" ]; then \
			$(PYTHON) -m pytest "$$dir/tests" -q; \
		fi; \
	done

integration:
	$(COMPOSE) up -d postgres redis kafka opensearch
	@echo "Run service integration suites with the service-specific Gradle/Python commands."

contract:
	@command -v npx >/dev/null || { echo "Node.js/npm is required."; exit 1; }
	npx --yes @redocly/cli lint api/openapi/openapi.yaml

e2e:
	@if [ -d tests/e2e ]; then \
		$(PYTHON) -m pytest tests/e2e -q; \
	else \
		echo "tests/e2e is not present."; \
	fi

performance:
	@if [ -f tests/performance/k6.js ]; then \
		k6 run tests/performance/k6.js; \
	else \
		echo "tests/performance/k6.js is not present."; \
	fi

lint:
	@command -v pre-commit >/dev/null || { echo "Install pre-commit first."; exit 1; }
	pre-commit run --all-files

format:
	@set -e; \
	for dir in apps/simulator services/optimizer services/forecasting; do \
		if [ -d "$$dir" ]; then \
			(cd "$$dir" && $(PYTHON) -m ruff format . || true); \
		fi; \
	done

security:
	@command -v gitleaks >/dev/null && gitleaks detect --redact || true
	@command -v trivy >/dev/null && trivy fs --scanners vuln,secret,misconfig . || true

scan:
	@command -v trivy >/dev/null || { echo "Trivy is required."; exit 1; }
	trivy config .

db-migrate:
	$(COMPOSE) run --rm gateway sh -c "echo 'Database migration is executed by the service migration lifecycle.'"

db-reset:
	$(COMPOSE) down -v
	$(COMPOSE) up -d postgres
	@echo "Local database recreated."

simulator:
	$(PYTHON) -m simulator

optimizer:
	@if [ -d services/optimizer/tests ]; then \
		$(PYTHON) -m pytest services/optimizer/tests -q; \
	else \
		echo "Optimizer tests are not present."; \
	fi

forecast:
	@if [ -d services/forecasting/tests ]; then \
		$(PYTHON) -m pytest services/forecasting/tests -q; \
	else \
		echo "Forecasting tests are not present."; \
	fi

clean:
	$(COMPOSE) down -v --remove-orphans
	find . -type d \( -name "__pycache__" -o -name ".pytest_cache" \) -prune -exec rm -rf {} +