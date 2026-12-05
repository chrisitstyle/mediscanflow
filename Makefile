COMPOSE_FILE=infra/docker-compose.yml
COMPOSE_GPU_FILE=infra/docker-compose-gpu.yml
COMPOSE_CPU=docker compose -f $(COMPOSE_FILE)
COMPOSE_GPU=$(COMPOSE_CPU) -f $(COMPOSE_GPU_FILE)

BACKEND_DIR=services/medical-platform-service
BACKEND_PROFILE?=dev

.PHONY: up up-nc up-detached up-detached-nc \
        up-v up-nc-v up-detached-v up-detached-nc-v \
        up-gpu up-gpu-nc up-gpu-detached up-gpu-detached-nc \
        up-gpu-v up-gpu-nc-v up-gpu-detached-v up-gpu-detached-nc-v \
        down down-v backend backend-dev backend-prod backend-test

# CPU
up:
	$(COMPOSE_CPU) up --build

up-nc:
	$(COMPOSE_CPU) build --no-cache
	$(COMPOSE_CPU) up

up-detached:
	$(COMPOSE_CPU) up -d --build

up-detached-nc:
	$(COMPOSE_CPU) build --no-cache
	$(COMPOSE_CPU) up -d

# CPU with volume removal
up-v: down-v
	$(MAKE) up

up-nc-v: down-v
	$(MAKE) up-nc

up-detached-v: down-v
	$(MAKE) up-detached

up-detached-nc-v: down-v
	$(MAKE) up-detached-nc

# GPU
up-gpu:
	$(COMPOSE_GPU) up --build

up-gpu-nc:
	$(COMPOSE_GPU) build --no-cache
	$(COMPOSE_GPU) up

up-gpu-detached:
	$(COMPOSE_GPU) up -d --build

up-gpu-detached-nc:
	$(COMPOSE_GPU) build --no-cache
	$(COMPOSE_GPU) up -d

# GPU with volume removal
up-gpu-v: down-v
	$(MAKE) up-gpu

up-gpu-nc-v: down-v
	$(MAKE) up-gpu-nc

up-gpu-detached-v: down-v
	$(MAKE) up-gpu-detached

up-gpu-detached-nc-v: down-v
	$(MAKE) up-gpu-detached-nc

# shutdown
down:
	$(COMPOSE_CPU) down

# WARNING: removes Compose-managed data volumes
down-v:
	$(COMPOSE_CPU) down -v

# Backend
backend:
	cd $(BACKEND_DIR) && SPRING_PROFILES_ACTIVE=$(BACKEND_PROFILE) ./gradlew bootRun

backend-dev:
	cd $(BACKEND_DIR) && SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun

backend-prod:
	cd $(BACKEND_DIR) && SPRING_PROFILES_ACTIVE=prod ./gradlew bootRun

backend-test:
	cd $(BACKEND_DIR) && ./gradlew test