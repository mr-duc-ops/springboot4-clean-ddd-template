#!/bin/bash
# ==============================================================================
# SRE/Operations Monitoring: Healthcheck Script
# ==============================================================================

set -e

# ANSI Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[HEALTH-INFO]${NC} $1"; }
log_warn() { echo -e "${YELLOW}[HEALTH-WARN]${NC} $1"; }
log_err()  { echo -e "${RED}[HEALTH-ERR]${NC} $1"; }

# Check for .env to find port configuration
PUBLIC_APP_PORT=8080
if [ -f .env ]; then
    PUBLIC_APP_PORT=$(grep -E "^PUBLIC_APP_PORT=" .env | cut -d= -f2 || echo "8080")
fi

# 1. Check Container Health Status via Docker Daemon
log_info "Verifying Docker containers status..."
CONTAINERS=("app_service" "app_database")

for CONTAINER in "${CONTAINERS[@]}"; do
    if ! docker ps --format '{{.Names}}' | grep -q "^${CONTAINER}$"; then
        log_err "Container $CONTAINER is NOT running!"
        exit 1
    fi
    
    HEALTH_STATUS=$(docker inspect --format '{{json .State.Health.Status}}' "$CONTAINER" 2>/dev/null || echo "\"unknown\"")
    log_info "Container $CONTAINER state: $HEALTH_STATUS"
    
    if [ "$HEALTH_STATUS" = "\"unhealthy\"" ]; then
        log_err "Container $CONTAINER reports UNHEALTHY status!"
        exit 1
    fi
done

# 2. Check HTTP API Endpoint from Host
HEALTH_URL="http://localhost:${PUBLIC_APP_PORT}/actuator/health"
log_info "Checking API health endpoint: $HEALTH_URL..."

set +e
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$HEALTH_URL" || echo "000")
set -e

if [ "$HTTP_STATUS" -eq 200 ]; then
    log_info "API is running and reports HEALTHY (HTTP 200)!"
    
    # Optional check: Parse the status JSON
    BODY=$(curl -s "$HEALTH_URL" || echo "")
    if [[ "$BODY" == *"\"status\":\"UP\""* ]]; then
         log_info "Actuator Health Status: UP. All systems nominal!"
    else
         log_warn "API is up but Actuator status details are not UP: $BODY"
    fi
    exit 0
else
    log_err "API Healthcheck failed! HTTP response code: $HTTP_STATUS (Expected 200)"
    exit 1
fi
