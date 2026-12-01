-- AMPLIACIÓN (solo MariaDB). Procedimientos almacenados para probar CallableStatement.
-- SQLite no soporta procedimientos almacenados.
-- Ejecutar desde el cliente de MariaDB:
--     mariadb -u taller_app -p taller_mecanico < sql/procedimientos_mariadb.sql

DROP PROCEDURE IF EXISTS sp_listar_por_estado;
DROP PROCEDURE IF EXISTS sp_contar_por_estado;

DELIMITER //

CREATE PROCEDURE sp_listar_por_estado(IN p_estado VARCHAR(20))
BEGIN
    SELECT id, matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico
    FROM reparaciones
    WHERE estado = p_estado
    ORDER BY fecha_entrada, id;
END //

CREATE PROCEDURE sp_contar_por_estado(IN p_estado VARCHAR(20), OUT p_total INT)
BEGIN
    SELECT COUNT(*) INTO p_total FROM reparaciones WHERE estado = p_estado;
END //

DELIMITER ;
