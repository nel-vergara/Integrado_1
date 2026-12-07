#!/usr/bin/env bash
# Compila, prueba, publica el JAR y revierte si el health check falla.
# Ejecutar desde la raiz del proyecto en el servidor: sudo ./scripts/deploy.sh
set -euo pipefail
APP_DIR=${APP_DIR:-/opt/medina}
URL=${HEALTH_URL:-http://localhost:8080/actuator/health}

bash ./mvnw -B clean package
if [ -f "$APP_DIR/fragrance-app.jar" ]; then
  cp "$APP_DIR/fragrance-app.jar" "$APP_DIR/fragrance-app.jar.anterior"
fi
install -m 644 target/fragrance-app.jar "$APP_DIR/fragrance-app.jar"
systemctl restart fragrance-app

for _ in $(seq 1 30); do
  if curl -fs "$URL" >/dev/null; then echo "Despliegue correcto"; exit 0; fi
  sleep 2
done

echo "El health check fallo" >&2
if [ -f "$APP_DIR/fragrance-app.jar.anterior" ]; then
  cp "$APP_DIR/fragrance-app.jar.anterior" "$APP_DIR/fragrance-app.jar"
  systemctl restart fragrance-app
  echo "Se restauro la version anterior" >&2
fi
exit 1
