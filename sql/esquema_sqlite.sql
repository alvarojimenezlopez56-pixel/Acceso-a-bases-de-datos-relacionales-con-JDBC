-- Criterio e: estructura de la base de datos para Taller Mecánico (SQLite)
-- Relación 1:N -> un mecánico atiende muchas reparaciones; cada reparación tiene asignado un único mecánico.
-- Al volver a ejecutarlo, borra y recrea las tablas (primero la tabla hija).

DROP TABLE IF EXISTS reparaciones;
DROP TABLE IF EXISTS mecanicos;

CREATE TABLE mecanicos (
    id                       INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre                   TEXT    NOT NULL,
    especialidad             TEXT    NOT NULL DEFAULT 'Mecánica General',
    telefono                 TEXT,
    reparaciones_completadas INTEGER NOT NULL DEFAULT 0 CHECK (reparaciones_completadas >= 0)
);

CREATE TABLE reparaciones (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    matricula     TEXT    NOT NULL,
    descripcion   TEXT    NOT NULL,
    estado        TEXT    NOT NULL DEFAULT 'PENDIENTE'
                  CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'FINALIZADA')),
    coste         NUMERIC NOT NULL CHECK (coste >= 0),
    kilometros    INTEGER CHECK (kilometros IS NULL OR kilometros >= 0),
    fecha_entrada TEXT    NOT NULL,
    id_mecanico   INTEGER NOT NULL,
    FOREIGN KEY (id_mecanico) REFERENCES mecanicos (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);
