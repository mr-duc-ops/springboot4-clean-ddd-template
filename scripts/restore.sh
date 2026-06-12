#!/bin/bash
# ==============================================================================
# SRE/Operations: Database Recovery Strategy
# ==============================================================================

set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[RESTORE-INFO]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_warn() { echo -e "${YELLOW}[RESTORE-WARN]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; }
log_err()  { echo -e "${RED}[RESTORE-ERR]$(date +'%Y-%m-%d %H:%M:%S')${NC} $1"; exit 1; }

# 1. Environment Loading
if [ ! -f .env ]; then
    log_err ".env file is missing. Cannot perform restore without database credentials."
fi

export $(grep -v '^#' .env | xargs)

DB_CONTAINER="app_database"
DB_NAME="app_db"
DB_USER=${DB_USERNAME:-postgres}

# 2. Argument Processing / Interactive Selection
BACKUP_FILE=$1

if [ -z "$BACKUP_FILE" ]; then
    log_info "No backup file specified. Scanning backup directory..."
    BACKUPS=($(find ./backup -name "backup_${DB_NAME}_*.sql.gz" | sort -r || true))
    
    if [ ${#BACKUPS[@]} -eq 0 ]; then
        log_err "No backup files found in './backup' directory. Please provide path to backup file."
    fi
    
    log_info "Available backups (Newest first):"
    for i in "${!BACKUPS[@]}"; do
        echo "  [$i] ${BACKUPS[$i]}"
    done
    
    # Prompt user for index
    echo -n "Select backup file index to restore [0]: "
    read -r INDEX
    INDEX=${INDEX:-0}
    
    if ! [[ "$INDEX" =~ ^[0-9]+$ ]] || [ "$INDEX" -ge "${#BACKUPS[@]}" ]; then
        log_err "Invalid selection."
    fi
    
    BACKUP_FILE=${BACKUPS[$INDEX]}
fi

if [ ! -f "$BACKUP_FILE" ]; then
    log_err "Specified backup file does not exist: $BACKUP_FILE"
fi

log_warn "CRITICAL WARNING: RESTORING WILL OVERWRITE ALL EXISTING DATABASE TABLES AND DATA."
echo -n "Are you sure you want to proceed? (yes/no): "
read -r CONFIRM
if [ "$CONFIRM" != "yes" ]; then
    log_info "Restore operation canceled by user."
    exit 0
fi

# 3. Terminate Active Database Connections
# Principle: Highly Technical DBA Practice. PostgreSQL prevents drop/modify of schemas 
# when other sessions (like our running app_service) have active transaction pools open.
log_info "Gracefully terminating existing connections to database '$DB_NAME'..."
docker exec -i -e PGPASSWORD="$DB_PASSWORD" "$DB_CONTAINER" psql -U "$DB_USER" -d postgres -c \
    "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '${DB_NAME}' AND pid <> pg_backend_pid();" > /dev/null

# 4. Perform Restore
log_info "Restoring database from: $BACKUP_FILE..."
set +e
gunzip -c "$BACKUP_FILE" | docker exec -i -e PGPASSWORD="$DB_PASSWORD" "$DB_CONTAINER" psql -U "$DB_USER" -d "$DB_NAME" > /dev/null
RC=$?
set -e

if [ $RC -eq 0 ]; then
    log_info "Database restored successfully!"
    
    # 5. Quick Verification
    log_info "Performing integrity check on restored database..."
    set +e
    USER_COUNT=$(docker exec -i -e PGPASSWORD="$DB_PASSWORD" "$DB_CONTAINER" psql -U "$DB_USER" -d "$DB_NAME" -t -A -c "SELECT COUNT(*) FROM users;" 2>/dev/null)
    VERIFY_RC=$?
    set -e
    
    if [ $VERIFY_RC -eq 0 ]; then
        log_info "Restoration Verified: 'users' table exists and contains $USER_COUNT user(s)."
    else
        log_warn "Post-restore check failed or 'users' table does not exist. Schema may be empty!"
    fi
else
    log_err "Restore failed with return code: $RC"
fi
