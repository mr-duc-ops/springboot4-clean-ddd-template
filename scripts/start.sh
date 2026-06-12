#!/bin/bash
# ==============================================================================
# Platform Control Script: Start Environment
# ==============================================================================

set -e

# ANSI Color Codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m' # No Color

log_info() { echo -e "${GREEN}[INFO]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_err()  { echo -e "${RED}[ERROR]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; exit 1; }

# 1. Dependency Validation
command -v docker >/dev/null 2>&1 || log_err "Docker is not installed. Please install Docker before continuing."
command -v docker-compose >/dev/null 2>&1 || { 
    docker compose version >/dev/null 2>&1 || log_err "Docker Compose is not installed."
}

# Determine Docker Compose Command (v1 vs v2)
COMPOSE_CMD="docker compose"
if ! docker compose version >/dev/null 2>&1; then
    COMPOSE_CMD="docker-compose"
fi

# 2. Environment Verification
if [ ! -f .env ]; then
    log_warn ".env file not found. Copying .env.example to .env..."
    cp .env.example .env
    log_warn ".env file created. PLEASE EDIT .env AND ADD SECURE PRODUCTION PASSWORDS!"
fi

# Load variables
export $(grep -v '^#' .env | xargs)

# 3. Handle Arguments
ENV=${1:-dev}

if [ "$ENV" = "dev" ]; then
    log_info "Starting DEVELOPMENT environment (Hot-reloading enabled)..."
    $COMPOSE_CMD --env-file .env -f docker-compose.yml -f docker-compose.dev.yml up --build -d
    log_info "Development environment is spinning up!"
log_info "Waiting for DB to be ready..."
docker exec app_database bash -c "until pg_isready -h localhost -U ${DB_USERNAME:-postgres}; do echo waiting for db; sleep 2; done"
    log_info "App URL: http://localhost:8080"
    log_info "PostgreSQL: localhost:5432"
    log_info "To view logs, run: ./scripts/start.sh logs"
elif [ "$ENV" = "prod" ]; then
    log_info "Starting PRODUCTION environment (Hardened, Secure)..."
    # ...existing code...
    if [ "$DB_PASSWORD" = "YOUR_STRONG_DATABASE_PASSWORD_HERE" ] || [ -z "$DB_PASSWORD" ]; then
        log_err "CRITICAL: DB_PASSWORD in .env is using default template. Please change it to a strong secret!"
    fi
    $COMPOSE_CMD --env-file .env -f docker-compose.yml -f docker-compose.prod.yml up --build -d
    log_info "Production environment is spinning up!"
    log_info "App is listening on mapped port: $PUBLIC_APP_PORT"
    log_info "PostgreSQL port 5432 is ISOLATED and NOT exposed to the internet."
elif [ "$ENV" = "logs" ]; then
    log_info "Attaching to active container logs..."
    $COMPOSE_CMD --env-file .env -f docker-compose.yml logs -f
else
    log_err "Invalid environment argument. Use: ./scripts/start.sh [dev|prod|logs]"
fi
