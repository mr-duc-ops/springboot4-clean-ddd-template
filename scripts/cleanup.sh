#!/bin/bash
# ==============================================================================
# SRE/Operations: Disk Cleanup & Maintenance
# ==============================================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[0;33m'
RED='\033[0;31m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[CLEANUP-INFO]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_warn() { echo -e "${YELLOW}[CLEANUP-WARN]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }

# 1. Clean Dangling Docker Images and Build Cache (BuildKit)
log_info "Initiating cleanup of dangling images, layers and build cache..."
docker image prune -f

# 2. Ask or clear stopped containers (dangling)
log_info "Cleaning up stopped containers and unused networks..."
docker container prune -f
docker network prune -f

# 3. Handle Docker Log Rotation / Truncation
log_info "Truncating active container log files to prevent disk exhaustion..."
# Locate the JSON log file directories on standard Linux systems
LOG_FILES=$(find /var/lib/docker/containers/ -name "*-json.log" 2>/dev/null || true)

if [ -n "$LOG_FILES" ]; then
    for LOG_FILE in $LOG_FILES; do
        SIZE=$(du -sh "$LOG_FILE" | cut -f1)
        log_info "Truncating log file: $LOG_FILE (Current Size: $SIZE)"
        # Safe log rotation/clearing on live system without restarting docker daemon
        cat /dev/null > "$LOG_FILE"
    done
    log_info "Live log truncation completed."
else
    # Host permission might restrict access to /var/lib/docker. Fallback to container log cleaning advice.
    log_warn "Access to /var/lib/docker/containers denied or not found. Relying on Docker Compose log limits."
fi

# 4. Show current disk space of Docker
log_info "Current Docker Disk Usage:"
docker system df

log_info "System cleanup sequence successfully completed!"
