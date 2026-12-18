-- VetCare - Base de datos de la version final
-- Grupo 6 - Desarrollo de Aplicaciones Web y Patrones
-- Script para una instalacion NUEVA en un entorno local de desarrollo.
-- No ejecutar sobre una base que ya contiene registros.
-- Las cuentas y los registros incluidos son datos ficticios de demostracion.
-- Las contrasenas de demostracion se almacenan como hashes BCrypt.
-- No utilizar estas cuentas en un entorno de produccion.

CREATE DATABASE IF NOT EXISTS vetcare_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE vetcare_db;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_usuario),
    UNIQUE (correo)
) ENGINE = InnoDB;

-- Tabla de mascotas
CREATE TABLE IF NOT EXISTS mascota (
    id_mascota BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(100),
    edad INT NOT NULL CHECK (edad >= 0),
    id_cliente BIGINT NOT NULL,
    PRIMARY KEY (id_mascota),
    CONSTRAINT fk_mascota_usuario
        FOREIGN KEY (id_cliente) REFERENCES usuario(id_usuario)
) ENGINE = InnoDB;

-- Tabla de citas
CREATE TABLE IF NOT EXISTS cita (
    id_cita BIGINT NOT NULL AUTO_INCREMENT,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    id_mascota BIGINT NOT NULL,
    id_veterinario BIGINT NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    PRIMARY KEY (id_cita),
    CONSTRAINT fk_cita_mascota
        FOREIGN KEY (id_mascota) REFERENCES mascota(id_mascota),
    CONSTRAINT fk_cita_veterinario
        FOREIGN KEY (id_veterinario) REFERENCES usuario(id_usuario)
) ENGINE = InnoDB;

-- Tabla de historiales medicos
CREATE TABLE IF NOT EXISTS historial_medico (
    id_historial BIGINT NOT NULL AUTO_INCREMENT,
    fecha DATE NOT NULL,
    diagnostico VARCHAR(255) NOT NULL,
    tratamiento VARCHAR(255) NOT NULL,
    observaciones VARCHAR(255),
    id_mascota BIGINT NOT NULL,
    id_veterinario BIGINT NOT NULL,
    PRIMARY KEY (id_historial),
    CONSTRAINT fk_historial_mascota
        FOREIGN KEY (id_mascota) REFERENCES mascota(id_mascota),
    CONSTRAINT fk_historial_veterinario
        FOREIGN KEY (id_veterinario) REFERENCES usuario(id_usuario)
) ENGINE = InnoDB;

-- Datos de ejemplo (cargar solamente en una base vacia).
-- Si alguna tabla ya contiene registros, se omiten todos los datos de ejemplo.
SET @cargar_ejemplos = (
    NOT EXISTS (SELECT 1 FROM usuario)
    AND NOT EXISTS (SELECT 1 FROM mascota)
    AND NOT EXISTS (SELECT 1 FROM cita)
    AND NOT EXISTS (SELECT 1 FROM historial_medico)
);

START TRANSACTION;

-- Usuarios de demostracion (hashed con BCrypt)
INSERT INTO usuario (id_usuario, nombre, correo, contrasena, rol, estado)
SELECT 1, 'Ana Vargas', 'ana.admin@ejemplo.com',
       '$2b$10$UH2Zh9nCtAvm90gir85ASergfL2585sSe.auS91R.D1Tp7x1ud9j6', 'ADMIN', TRUE
WHERE @cargar_ejemplos
UNION ALL
SELECT 2, 'Carlos Mora', 'carlos.cliente@ejemplo.com',
       '$2b$10$K9xJQBz/1QHRsp.vN2U.t.sOVL.PSaFoGs8HW7cB.jZY3t/1MRFPO', 'CLIENTE', TRUE
WHERE @cargar_ejemplos
UNION ALL
SELECT 3, 'Laura Jiménez', 'laura.vet@ejemplo.com',
       '$2b$10$UBLAu2u1IHBdHjjGtS6owudZzhGasGaUyAJHDdaP9rym2OiSSipO2', 'VETERINARIO', TRUE
WHERE @cargar_ejemplos;

-- Mascotas de demostracion
INSERT INTO mascota (id_mascota, nombre, especie, raza, edad, id_cliente)
SELECT 1, 'Luna', 'Perro', 'Labrador', 3, 2
WHERE @cargar_ejemplos
UNION ALL
SELECT 2, 'Michi', 'Gato', 'Mestizo', 2, 2
WHERE @cargar_ejemplos;

-- Cita de demostracion
INSERT INTO cita (fecha, hora, estado, id_mascota, id_veterinario, motivo)
SELECT '2026-11-20', '09:30:00', 'PENDIENTE', 1, 3, 'Control general'
WHERE @cargar_ejemplos;

-- Historial medico de demostracion
INSERT INTO historial_medico
    (fecha, diagnostico, tratamiento, observaciones, id_mascota, id_veterinario)
SELECT '2026-10-20', 'Control general', 'Revisión preventiva',
       'Mascota en buen estado', 1, 3
WHERE @cargar_ejemplos;

COMMIT;
