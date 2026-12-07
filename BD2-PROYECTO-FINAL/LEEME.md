# Medina Fragrances: cómo ejecutarlo en VS Code

1. Instalar JDK 17 o superior y la extensión **Extension Pack for Java**.
2. Abrir esta carpeta (la que contiene `pom.xml`) y esperar a que Maven descargue las dependencias (requiere internet).
3. En *Run and Debug*, elegir **Medina - local (H2)** y presionar F5.
   Por terminal: `.\mvnw.cmd spring-boot:run`
4. Abrir http://localhost:8080

No necesita instalar una base de datos. Administrador de la base local nueva: `jahirortizbr@gmail.com` / `123456` (solo desarrollo).

**PostgreSQL:** crear la base `bd_fragrances` y elegir **Medina - PostgreSQL**. Usuario `postgres` y clave `1234` por defecto; se cambian con las variables `DB_USERNAME` y `DB_PASSWORD`.

**Pruebas:** `.\mvnw.cmd clean test`

Vacíe el carrito guardado de la versión anterior antes de probar una compra.

El informe del capítulo 5 está en `docs/`.
