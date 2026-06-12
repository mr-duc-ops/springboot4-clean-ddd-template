#!/bin/bash
# ==============================================================================
# SRE/Operations: Database Backup Strategy
# ==============================================================================

set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[BACKUP-INFO]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_warn() { echo -e "${YELLOW}[BACKUP-WARN]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_err()  { echo -e "${RED}[BACKUP-ERR]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; exit 1; }

# 1. Environment and Constants Setup
BACKUP_DIR="./backup"
mkdir -p "$BACKUP_DIR"

if [ ! -f .env ]; then
    log_err ".env file is missing. Cannot perform backup without credentials."
fi

# Load variables
export $(grep -v '^#' .env | xargs)

DB_CONTAINER="app_database"
DB_NAME="app_db"
DB_USER=${DB_USERNAME:-postgres}
RETENTION_DAYS=30

TIMESTAMP=$(date +'%Y%m%d_%H%M%S')
BACKUP_FILE="${BACKUP_DIR}/backup_${DB_NAME}_${TIMESTAMP}.sql.gz"

# 2. Check if Database Container is Active
if ! docker ps --format '{{.Names}}' | grep -q "^${DB_CONTAINER}$"; then
    log_err "Database container '$DB_CONTAINER' is not running. Backup aborted."
fi

log_info "Initiating pg_dump inside container '$DB_CONTAINER'..."

# 3. Perform pg_dump and Compress on the Fly
# pg_dump options:
# -c: clean/drop database objects before recreating
# -U: database user
# -d: database name
set +e
docker exec -e PGPASSWORD="$DB_PASSWORD" "$DB_CONTAINER" pg_dump -U "$DB_USER" -d "$DB_NAME" -c | gzip > "$BACKUP_FILE"
RC=$?
set -e

if [ $RC -eq 0 ]; then
    # Principle: Security Hardening - Restrict file permissions of backup (credentials/sensitive info inside!)
    chmod 600 "$BACKUP_FILE"
    
    # 4. Verify Backup File Size is Not Zero
    SIZE_KB=$(du -k "$BACKUP_FILE" | cut -f1)
    if [ "$SIZE_KB" -gt 0 ]; then
        log_info "Backup created successfully! Location: $BACKUP_FILE (Size: ${SIZE_KB} KB)"
    else
        log_err "Backup file created but it is EMPTY (0 KB). Review database configurations!"
    fi
else
    # Cleanup failed partial backup
    rm -f "$BACKUP_FILE"
    log_err "Database dump failed. Exit code: $RC"
fi

# 5. Enforce Retention Policy (Clean up backups older than RETENTION_DAYS)
log_info "Applying backup retention policy (older than $RETENTION_DAYS days)..."
set +e
OLD_BACKUPS=$(find "$BACKUP_DIR" -name "backup_${DB_NAME}_*.sql.gz" -mtime +"$RETENTION_DAYS")
set -e

if [ -n "$OLD_BACKUPS" ]; then
    for FILE in $OLD_BACKUPS; do
        log_warn "Deleting expired backup: $FILE"
        rm -f "$FILE"
    done
    log_info "Retention cleanup finished."
else
    log_info "No backups found exceeding $RETENTION_DAYS days. Skipping retention cleanup."
fi

log_info "Database backup process completed successfully."
