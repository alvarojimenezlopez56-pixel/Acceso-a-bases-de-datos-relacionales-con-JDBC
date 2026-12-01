-- Ejecutar UNA VEZ como administrador (root) en MariaDB: crea la BD del taller y un usuario
-- con permisos SOLO sobre ella (nunca usar root desde la aplicación Java).
-- CAMBIA 'CAMBIA_ESTA_CLAVE' por una contraseña real y no la subas a Git.

CREATE DATABASE IF NOT EXISTS taller_mecanico CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'taller_app'@'localhost' IDENTIFIED BY 'CAMBIA_ESTA_CLAVE';
GRANT ALL PRIVILEGES ON taller_mecanico.* TO 'taller_app'@'localhost';
FLUSH PRIVILEGES;
