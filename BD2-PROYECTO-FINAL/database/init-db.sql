-- 1. CREAR LA BASE DE DATOS (Nota: En PostgreSQL, se recomienda ejecutar esto por separado)
-- Si estás usando DBeaver conectado a la base 'postgres', ejecuta esta línea primero:
-- CREATE DATABASE bd_fragrances;

-- Una vez creada, conéctate a 'bd_fragrances' para ejecutar el siguiente bloque:

-- 2. CREAR TABLA USUARIO
CREATE TABLE IF NOT EXISTS usuario (
  id SERIAL NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL,
  password VARCHAR(255) NOT NULL,
  telefono VARCHAR(9) NOT NULL,
  dni VARCHAR(8) NOT NULL,
  direccion VARCHAR(200) NOT NULL,
  rol VARCHAR(20) NOT NULL DEFAULT 'CLIENTE',
  PRIMARY KEY (id),
  CONSTRAINT uk_usuario_email UNIQUE (email),
  CONSTRAINT uk_usuario_dni UNIQUE (dni)
);

-- 3. INSERTAR USUARIO ADMINISTRADOR (Sintaxis válida para PostgreSQL)
INSERT INTO usuario (nombre, email, password, telefono, dni, direccion, rol)
SELECT 'Grace Galán', 'mindsgraceluu@gmail.com', 'Ariana18.', '952729036', '73203436', 'Calle los pinos 441, Puente Piedra', 'ADMIN'
WHERE NOT EXISTS (
  SELECT 1 FROM usuario WHERE email = 'mindsgraceluu@gmail.com' OR dni = '73203436'
);

-- 4. CREAR TABLA PRODUCTO
CREATE TABLE IF NOT EXISTS producto (
  id SERIAL NOT NULL,
  nombre VARCHAR(150) NOT NULL,
  marca VARCHAR(100) NOT NULL,
  precio DOUBLE PRECISION NOT NULL, -- En Postgres se usa DOUBLE PRECISION o NUMERIC
  descripcion VARCHAR(300),
  categoria VARCHAR(50),
  image_url VARCHAR(255),
  descuento_label VARCHAR(50),
  stock INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

-- 5. CREAR TABLA CONTACTO
CREATE TABLE IF NOT EXISTS contacto (
  id SERIAL NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL,
  asunto VARCHAR(150) NOT NULL,
  mensaje VARCHAR(1000) NOT NULL,
  fecha TIMESTAMP(6), -- En Postgres se usa TIMESTAMP en lugar de DATETIME
  PRIMARY KEY (id)
);

-- 6. CREAR TABLA PEDIDO
CREATE TABLE IF NOT EXISTS pedido (
  id SERIAL NOT NULL,
  usuario_id INT NOT NULL,
  producto_id INT NOT NULL,
  cantidad INT NOT NULL,
  total DOUBLE PRECISION NOT NULL,
  fecha TIMESTAMP(6),
  estado VARCHAR(50),
  metodo_pago VARCHAR(50),
  metodo_entrega VARCHAR(50),
  direccion_entrega VARCHAR(200),
  telefono_contacto VARCHAR(20),
  notas VARCHAR(500),
  PRIMARY KEY (id),
  CONSTRAINT fk_pedido_usuario
    FOREIGN KEY (usuario_id) REFERENCES usuario (id),
  CONSTRAINT fk_pedido_producto
    FOREIGN KEY (producto_id) REFERENCES producto (id)
);

-- 7. CREACIÓN DE ÍNDICES ADICIONALES (Reemplaza los 'KEY idx' implícitos de MySQL)
CREATE INDEX IF NOT EXISTS idx_pedido_usuario ON pedido (usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedido_producto ON pedido (producto_id);
