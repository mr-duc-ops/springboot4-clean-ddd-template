#!/bin/bash
# ==============================================================================
# Platform Control Script: Stop Environment
# ==============================================================================

set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[INFO]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_err()  { echo -e "${RED}[ERROR]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; exit 1; }

# Determine Docker Compose Command
COMPOSE_CMD="docker compose"
if ! docker compose version >/dev/null 2>&1; then
    COMPOSE_CMD="docker-compose"
fi

ENV=${1:-dev}
PRUNE_VOLUMES=$2

# Check if .env exists
if [ -f .env ]; then
    export $(grep -v '^#' .env | xargs)
fi

DOWN_FLAGS=""
if [ "$PRUNE_VOLUMES" = "--with-volumes" ]; then
    log_warn "WARNING: --with-volumes specified. This will PERMANENTLY DELETE all database volumes!"
    DOWN_FLAGS="-v"
fi

if [ "$ENV" = "dev" ]; then
    log_info "Stopping DEVELOPMENT environment..."
    $COMPOSE_CMD --env-file .env -f docker-compose.yml -f docker-compose.dev.yml down $DOWN_FLAGS
    log_info "Development environment stopped successfully."
elif [ "$ENV" = "prod" ]; then
    log_info "Stopping PRODUCTION environment..."
    $COMPOSE_CMD --env-file .env -f docker-compose.yml -f docker-compose.prod.yml down $DOWN_FLAGS
    log_info "Production environment stopped successfully."
else
    log_err "Invalid environment argument. Use: ./scripts/stop.sh [dev|prod] [--with-volumes]"
fi
