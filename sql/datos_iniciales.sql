-- Datos iniciales de prueba para el Taller Mecánico PuntoJS (válidos para SQLite y MariaDB).
-- Ejecutar después de crear el esquema.

INSERT INTO mecanicos (nombre, especialidad, telefono, reparaciones_completadas) VALUES ('Antonio Ruiz', 'Motor y Distribución', '611223344', 1);
INSERT INTO mecanicos (nombre, especialidad, telefono, reparaciones_completadas) VALUES ('Laura Gómez', 'Electricidad y Diagnosis', '622334455', 1);
INSERT INTO mecanicos (nombre, especialidad, telefono, reparaciones_completadas) VALUES ('Javier Morales', 'Chapa y Pintura', NULL, 0);

INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) VALUES ('1234-BBB', 'Cambio de aceite y filtros', 'FINALIZADA', 185.50, 145000, '2026-11-18', 1);
INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) VALUES ('5678-FGT', 'Sustitución kit de embrague', 'EN_CURSO', 420.00, 89000, '2026-11-20', 1);
INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) VALUES ('9012-HJK', 'Diagnóstico fallo centralita ABS', 'PENDIENTE', 120.00, NULL, '2026-11-21', 2);
INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) VALUES ('3456-KLM', 'Revisión sistema híbrido', 'FINALIZADA', 290.00, 32000, '2026-11-22', 2);
INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) VALUES ('7890-NPQ', 'Pintado aleta delantera derecha', 'PENDIENTE', 340.75, 115000, '2026-11-23', 3);
