---
title: "Capítulo 5: Calidad, Despliegue y Mantenimiento"
subtitle: "Medina Fragrances (Java 17, Spring Boot 3.3.5)"
lang: es
---

# 5.1. Pruebas de Software y Seguridad

## Enfoque TDD

El ciclo que se aplica a cada cambio es **Rojo** (escribir una prueba que falla), **Verde** (escribir el código mínimo para que pase) y **Refactorizar** (mejorar sin romper las pruebas).

Las pruebas incluidas se escribieron junto con las correcciones de esta versión, sobre un proyecto ya existente. Por ello no constituyen un historial TDD completo. Para evidenciar el ciclo, registre una funcionalidad nueva con tres capturas: prueba fallida, prueba aprobada y código refactorizado.

Herramientas: JUnit 5, Mockito, Spring Boot Test, MockMvc, Spring Security Test, H2 en memoria y JaCoCo.

## Definición de pruebas

| ID | Tipo | Clase y comportamiento esperado | Resultado |
|:--|:--|:------|:--|
| U01 | Unitaria | PrecioOfertaTest: decant de 10 ml cuesta S/ 85.50 | |
| U02 | Unitaria | PrecioOfertaTest: decant de 3 ml cuesta S/ 13.00 | |
| U03 | Unitaria | PrecioOfertaTest: sin tamaño equivale a 5 ml | |
| U04 | Unitaria | PrecioOfertaTest: destacado de portada cuesta S/ 450 | |
| U05 | Unitaria | PrecioOfertaTest: rechaza artículos desconocidos | |
| U06 | Unitaria | CheckoutServiceTest: calcula total y descuenta stock | |
| U07 | Unitaria | CheckoutServiceTest: rechaza stock insuficiente | |
| U08 | Unitaria | CheckoutServiceTest: rechaza cantidad negativa | |
| U09 | Unitaria | CheckoutServiceTest: rechaza carrito vacío | |
| U10 | Unitaria | UsuarioServiceTest: cifra la clave y asigna rol CLIENTE | |
| I01 | Integración | El contexto de Spring inicia | |
| I02 | Integración | El catálogo es público | |
| I03 | Integración | El health check responde UP | |
| I04 | Integración | Exportar Excel sin sesión redirige al login | |
| I05 | Integración | Un cliente no accede a administración ni métricas (403) | |
| I06 | Integración | Un POST sin token CSRF se rechaza (403) | |
| I07 | Integración | Un formulario inválido con token muestra errores | |

## Informe de ejecución

Ejecutar `mvnw.cmd clean test` en Windows, o `./mvnw clean test` en Linux. Completar la columna *Resultado* y la tabla siguiente con la salida real.

| Dato | Valor |
|:---|:---|
| Fecha y responsable | |
| Pruebas ejecutadas / fallidas / omitidas | |
| Cobertura de líneas (target/site/jacoco/index.html) | |
| Evidencia (captura de BUILD SUCCESS) | |

## Reporte de seguridad: levantamiento de observaciones

Herramienta aplicada: **revisión manual del código**. Las correcciones están en el código; su verificación en ejecución corresponde a las pruebas indicadas y a las comprobaciones manuales.

| N.º | Severidad | Observación | Corrección aplicada |
|:-|:--|:-----|:-----|
| S01 | Alta | El checkout aceptaba el precio enviado por el navegador | El precio se obtiene en el servidor |
| S02 | Alta | Protección CSRF deshabilitada | Habilitada; solo se excluye la consola H2 |
| S03 | Alta | Exportación a Excel accesible sin sesión | Requiere rol ADMIN |
| S04 | Alta | Login simulado que guardaba contraseñas en localStorage | Eliminado; se borran los datos anteriores |
| S05 | Media | El panel enviaba el hash de la clave en un campo visible | Campo vacío; solo cambia si se escribe una clave |
| S06 | Media | Se podía comprar más que el stock disponible | Validación de stock y transacción |
| S07 | Media | La ruta `/{page}.html` abría plantillas según la URL | Ruta eliminada |
| S08 | Media | CORS permitía métodos de escritura desde cualquier origen | Solo GET y OPTIONS |
| S09 | Media | Nombre y descripción del carrito se insertaban sin escapar en el panel lateral | Se escapan en main.js |
| S10 | Media | Credenciales fijas para producción | El perfil prod usa variables de entorno |

Pendientes:

- `database/init-db.sql` contiene un usuario administrador con contraseña en texto plano. No ejecutarlo en producción; cambiar esa clave y retirarla del script.
- Los perfiles local y postgres usan la clave inicial `123456`. Sirven solo para desarrollo.
- La página del carrito (`carrito.html`) inserta datos de localStorage sin escapar.
- No hay límite de intentos de inicio de sesión.
- La consola H2 está habilitada en el perfil local; no usar ese perfil en un servidor accesible.
- Las operaciones POST, PUT y DELETE de la API REST requieren sesión de administrador y token CSRF.

## Análisis con herramientas (por ejecutar)

| Herramienta | Cómo ejecutarla | Hallazgos |
|:--|:----|:--|
| OWASP Dependency-Check | `mvnw.cmd verify -Psecurity` (la primera descarga es lenta; se recomienda una clave de API de NVD) | |
| OWASP ZAP | Escaneo base sobre `http://localhost:8080`, solo en un entorno propio | |

# 5.2. Despliegue de la Aplicación

## Empaquetado con Maven

`mvnw.cmd clean package` ejecuta las pruebas y genera `target/fragrance-app.jar`, un JAR ejecutable con Tomcat embebido.

## Perfiles

| Perfil | Base de datos | Uso |
|:--|:---|:---|
| local (por defecto) | H2 en archivo | Desarrollo en VS Code |
| postgres | PostgreSQL local | Desarrollo |
| prod | PostgreSQL, por variables de entorno | Producción o pruebas |
| test | H2 en memoria | Pruebas automáticas |

## Opción A: Docker Compose (entorno de pruebas)

1. Copiar `.env.example` como `.env` y cambiar las claves.
2. Ejecutar `docker compose up -d --build`.
3. Comprobar `docker compose ps` y abrir `http://localhost:8080/actuator/health`.

## Opción B: servidor Linux

1. Instalar Java 17, PostgreSQL y curl.
2. Crear la base `bd_fragrances` y un usuario propio de la aplicación.
3. Crear el usuario de sistema `medina`, las carpetas `/opt/medina/logs` y `/etc/medina`. Dar a `medina` la propiedad de `logs`.
4. Crear `/etc/medina/medina.env` (permisos 600) con `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `ADMIN_PASSWORD`.
5. Copiar `deploy/fragrance-app.service` a `/etc/systemd/system/`; ejecutar `systemctl daemon-reload` y `systemctl enable fragrance-app`.
6. Copiar la carpeta `scripts` a `/opt/medina/scripts`.
7. Desde la raíz del proyecto, ejecutar `sudo ./scripts/deploy.sh`. Si falla el health check, restaura el JAR anterior cuando existe.
8. Publicar con un proxy inverso con HTTPS (por ejemplo, Nginx) y no exponer el puerto 8080.

La reversión cambia solo el JAR, no el esquema. El proyecto usa `ddl-auto=update`: respaldar la base antes de desplegar. Como mejora, usar Flyway para versionar el esquema.

## Registro de pasos ejecutados

| Paso | Fecha | Responsable | Resultado y evidencia |
|:----|:--|:--|:---|
| Respaldo previo | | | |
| Empaquetado y pruebas | | | |
| Configuración del servidor | | | |
| Despliegue | | | |
| Health check y prueba funcional | | | |

# 5.3. Plan de Monitoreo

## Herramientas integradas

| Recurso | Información | Acceso |
|:---|:---|:--|
| `/actuator/health` | Estado general | Público (detalle solo ADMIN) |
| `/actuator/metrics` | JVM, HTTP y conexiones | ADMIN |
| `/actuator/prometheus` | Métricas en formato Prometheus | ADMIN |
| `/actuator/loggers` | Niveles de log | ADMIN |
| `scripts/healthcheck.sh` | Tres intentos y reinicio opcional | Cron |

El endpoint Prometheus usa la sesión de la aplicación. Antes de conectar un servidor Prometheus se debe configurar una autenticación para ese servicio. Prometheus y Grafana no están instalados en este proyecto.

## Mejores prácticas y umbrales propuestos

| Indicador | Alerta | Acción |
|:--|:--|:---|
| Health | Tres fallos | Revisar logs y base de datos; reiniciar |
| Respuestas 5xx | Más de 1 % en 5 min | Revisar por requestId |
| Latencia | Más de 2 s | Revisar consultas y recursos |
| Memoria JVM | Más de 85 % sostenido | Analizar consumo |
| Disco | Más de 80 % | Depurar logs y respaldos |

Estos umbrales son una propuesta; el script de cron solo automatiza la comprobación de salud.

## Logs estructurados

Se usa SLF4J y Logback. La consola muestra texto legible. El archivo `logs/fragrance-app.json` guarda un JSON por línea, con rotación diaria o a los 10 MB, retención de 30 días y límite de 500 MB. Cada petición registrada recibe un `requestId`, que también se devuelve en la cabecera `X-Request-Id`.

| Nivel | Uso |
|:-|:-----|
| ERROR | Fallos y respuestas 5xx |
| WARN | Respuestas 4xx, peticiones lentas, login fallido, stock insuficiente |
| INFO | Peticiones, inicio de sesión y compras |
| DEBUG | Diagnóstico en el perfil local |

El filtro de peticiones no registra parámetros ni cuerpos. El log de login fallido incluye la dirección IP, por lo que el acceso a los logs debe restringirse.

# 5.4. Plan de Mantenimiento

## Continuidad y recuperación

Objetivos propuestos: **RPO de 24 horas** (pérdida máxima de datos, con un respaldo diario correcto) y **RTO de 1 hora** (tiempo máximo para recuperar el servicio). Deben validarse con un simulacro. Se requiere además una copia fuera del servidor.

| Escenario | Recuperación |
|:---|:-------|
| La aplicación se detiene | systemd o Docker la reinician si el proceso termina; el cron revisa la salud en Linux con systemd |
| Despliegue defectuoso | deploy.sh restaura el JAR anterior |
| Datos dañados | Restaurar en una base nueva, validar y cambiar `DB_URL` |
| Pérdida del servidor | Preparar otro, restaurar la copia externa y desplegar |

## Cron jobs y política de backups

`deploy/crontab.txt` está pensado para la opción B (servidor Linux). Configura un respaldo diario a las 2:00 a.m. y una revisión de salud cada 5 minutos. La copia externa semanal viene comentada: requiere definir el destino. Con copia externa semanal, la pérdida del servidor puede implicar hasta 7 días de datos; para cumplir el RPO de 24 horas ante ese caso, programarla a diario.

Los respaldos usan `pg_dump` en formato custom, se comprueba que el archivo sea legible, se genera un SHA-256 y se conservan unos 14 días. Cubren la base de datos, no los archivos de configuración ni los logs.

## Scripts operativos

| Script | Función |
|:--|:----|
| scripts/backup.sh | Respaldo en Linux |
| scripts/restore.sh | Restauración; por defecto en `bd_fragrances_restore` |
| scripts/backup.ps1 | Respaldo en Windows (usar con el Programador de tareas) |
| scripts/healthcheck.sh | Verificación y reinicio opcional |
| scripts/deploy.sh | Compilación, despliegue y reversión del JAR |

**Prueba realizada (28/11/2026):** se cargó `init-db.sql` en PostgreSQL 16, se ejecutó `backup.sh` y se restauró con `restore.sh`. El checksum fue correcto, se recuperaron las cuatro tablas y la tabla usuario devolvió un registro. No se probaron backup.ps1, deploy.sh, healthcheck.sh ni cron.

## Calendario

| Frecuencia | Tarea |
|:--|:------|
| Diaria | Revisar respaldo y errores |
| Semanal | Verificar la copia externa y el espacio en disco |
| Mensual | Simulacro de restauración y actualización de dependencias |
| Antes de cada versión | Pruebas, análisis de seguridad y respaldo |
