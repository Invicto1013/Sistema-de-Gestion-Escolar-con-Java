-- Fase: catálogo de centros educativos (escuelas, liceos y politécnicos). Ejecutar en sige_db después de un respaldo.
-- Repetible: no borra ni duplica. No cambia la tabla usuarios ni ninguna consulta existente.
USE sige_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS centros_educativos (
    id_centro INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL,               -- PRINCIPAL, LIC-001...
    nombre VARCHAR(120) NOT NULL,
    tipo VARCHAR(20) NOT NULL,                 -- ESCUELA, LICEO o POLITECNICO
    provincia VARCHAR(60) NULL,
    direccion VARCHAR(200) NULL,
    telefono VARCHAR(20) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado_por INT NULL,                       -- sin FK: no bloquea el borrado de usuarios
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_centro_codigo (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Una fila por persona (personal, docente, estudiante o padre). Quien no tiene fila cuenta como del «Centro principal».
CREATE TABLE IF NOT EXISTS usuario_centro (
    id_usuario INT NOT NULL PRIMARY KEY,
    id_centro INT NOT NULL,
    asignado_por INT NULL,
    asignado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_usuario_centro_centro (id_centro),
    CONSTRAINT fk_usuario_centro_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_usuario_centro_centro FOREIGN KEY (id_centro) REFERENCES centros_educativos (id_centro)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO centros_educativos (codigo, nombre, tipo)
SELECT 'PRINCIPAL', 'Centro principal', 'ESCUELA' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM centros_educativos WHERE codigo = 'PRINCIPAL');

-- Las cuentas que ya existen (incluidas las de demostración) quedan en el Centro principal.
INSERT IGNORE INTO usuario_centro (id_usuario, id_centro)
SELECT u.id_usuario, (SELECT id_centro FROM centros_educativos WHERE codigo = 'PRINCIPAL')
FROM usuarios u;
