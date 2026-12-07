#!/usr/bin/env bash
# Uso: restore.sh <archivo.dump> [base_destino]
# Por defecto restaura en una base de prueba para no pisar produccion.
set -euo pipefail
ARCHIVO=${1:?Uso: restore.sh <archivo.dump> [base_destino]}
DESTINO=${2:-bd_fragrances_restore}
export PGHOST=${PGHOST:-localhost} PGUSER=${PGUSER:-postgres}

if [ -f "$ARCHIVO.sha256" ]; then
  (cd "$(dirname "$ARCHIVO")" && sha256sum -c "$(basename "$ARCHIVO").sha256")
fi
createdb "$DESTINO" 2>/dev/null || echo "La base $DESTINO ya existe; se reemplazaran sus objetos"
pg_restore --clean --if-exists --no-owner --exit-on-error -d "$DESTINO" "$ARCHIVO"
echo "Restauracion completada en $DESTINO"
