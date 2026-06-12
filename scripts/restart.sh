#!/bin/bash
# ==============================================================================
# Platform Control Script: Restart Environment
# ==============================================================================

set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[INFO]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_err()  { echo -e "${RED}[ERROR]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; exit 1; }

ENV=${1:-dev}

if [ "$ENV" != "dev" ] && [ "$ENV" != "prod" ]; then
    log_err "Invalid environment argument. Use: ./restart.sh [dev|prod]"
fi

log_info "Gracefully restarting environment: $ENV..."

# Stop the active setup
./scripts/stop.sh "$ENV"

# Start it back up
./scripts/start.sh "$ENV"

log_info "Restart sequence for $ENV complete!"
