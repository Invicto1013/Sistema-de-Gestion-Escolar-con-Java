-- Fase: pagos de la suscripción (PayPal). Repetible: solo crea la tabla si falta.
USE sige_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS pagos_suscripcion (
    id_pago INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    orden_paypal VARCHAR(64) NOT NULL,
    codigo_plan VARCHAR(20) NOT NULL,
    meses INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    moneda CHAR(3) NOT NULL DEFAULT 'USD',
    estado VARCHAR(12) NOT NULL DEFAULT 'CREADO',   -- CREADO, COMPLETADO o FALLIDO
    id_captura VARCHAR(64) NULL,
    creado_por INT NULL,                            -- sin FK: no bloquea el borrado de usuarios
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completado_en DATETIME NULL,
    vence_en DATE NULL,
    UNIQUE KEY uk_pago_orden (orden_paypal),
    INDEX idx_pago_estado (estado, creado_en)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
