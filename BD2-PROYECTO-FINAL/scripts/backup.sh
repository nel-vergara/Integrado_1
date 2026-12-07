#!/usr/bin/env bash
# Respaldo de PostgreSQL en formato custom, con verificacion, checksum y retencion.
# La clave se toma de ~/.pgpass o de la variable PGPASSWORD.
set -euo pipefail
umask 077
DB_NAME=${DB_NAME:-bd_fragrances}
export PGHOST=${PGHOST:-localhost} PGUSER=${PGUSER:-postgres}
BACKUP_DIR=${BACKUP_DIR:-/var/backups/medina}
RETENCION_DIAS=${RETENCION_DIAS:-14}

mkdir -p "$BACKUP_DIR"
ARCHIVO="$BACKUP_DIR/${DB_NAME}_$(date +%Y%m%d_%H%M%S).dump"
trap 'rm -f "$ARCHIVO.tmp"' EXIT

pg_dump -Fc -f "$ARCHIVO.tmp" "$DB_NAME"
pg_restore --list "$ARCHIVO.tmp" >/dev/null
mv "$ARCHIVO.tmp" "$ARCHIVO"
(cd "$BACKUP_DIR" && sha256sum "$(basename "$ARCHIVO")" > "$(basename "$ARCHIVO").sha256")
find "$BACKUP_DIR" -name "${DB_NAME}_*.dump*" -mtime +"$RETENCION_DIAS" -delete
echo "$(date '+%F %T') INFO respaldo creado: $ARCHIVO"
