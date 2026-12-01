-- Criterio e: estructura de la base de datos para Taller Mecánico (MariaDB)
-- La base de datos y el usuario limitado se crean antes con sql/crear_bd_mariadb.sql.

DROP TABLE IF EXISTS reparaciones;
DROP TABLE IF EXISTS mecanicos;

CREATE TABLE mecanicos (
    id                       INT AUTO_INCREMENT PRIMARY KEY,
    nombre                   VARCHAR(80) NOT NULL,
    especialidad             VARCHAR(50) NOT NULL DEFAULT 'Mecánica General',
    telefono                 VARCHAR(20),
    reparaciones_completadas INT NOT NULL DEFAULT 0,
    CONSTRAINT ck_mecanicos_rep CHECK (reparaciones_completadas >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE reparaciones (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    matricula     VARCHAR(15)   NOT NULL,
    descripcion   VARCHAR(120)  NOT NULL,
    estado        VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    coste         DECIMAL(10,2) NOT NULL,
    kilometros    INT,
    fecha_entrada DATE          NOT NULL,
    id_mecanico   INT           NOT NULL,
    CONSTRAINT ck_reparaciones_estado CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'FINALIZADA')),
    CONSTRAINT ck_reparaciones_coste CHECK (coste >= 0),
    CONSTRAINT ck_reparaciones_km CHECK (kilometros IS NULL OR kilometros >= 0),
    CONSTRAINT fk_reparaciones_mecanico FOREIGN KEY (id_mecanico) REFERENCES mecanicos (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
