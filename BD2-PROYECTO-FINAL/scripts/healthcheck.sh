#!/usr/bin/env bash
# Revisa la salud de la aplicacion; con --restart reinicia el servicio si no responde.
set -uo pipefail
URL=${HEALTH_URL:-http://localhost:8080/actuator/health}
for _ in 1 2 3; do
  if curl -fs --max-time 5 "$URL" | grep -q '"status":"UP"'; then exit 0; fi
  sleep 5
done
echo "$(date '+%F %T') ERROR la aplicacion no responde en $URL"
if [ "${1:-}" = "--restart" ]; then systemctl restart fragrance-app; fi
exit 1
