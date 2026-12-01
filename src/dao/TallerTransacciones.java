package dao;

import conexion.ConexionBD;
import modelo.Reparacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/**
 * Gestión de transacciones JDBC en el Taller Mecánico (Criterio j).
 * <p>Ejecuta dos operaciones dependientes de forma atómica:</p>
 * <ol>
 *   <li>Inserta una reparación finalizada recuperando su clave autogenerada.</li>
 *   <li>Incrementa el contador {@code reparaciones_completadas} del mecánico asignado.</li>
 * </ol>
 * <p>O se confirman ambas ({@code commit()}) o se deshacen las dos ({@code rollback()}).</p>
 */
public class TallerTransacciones {

    /**
     * Registra una reparación finalizada e incrementa el contador del mecánico en una única transacción.
     *
     * @param reparacion  datos de la reparación a insertar
     * @param forzarError si es {@code true}, lanza una excepción entre ambas operaciones para probar el rollback
     * @return identificador autogenerado de la nueva reparación
     * @throws SQLException si ocurre cualquier error (se ejecuta rollback antes de relanzar)
     */
    public int registrarReparacionYActualizarContador(Reparacion reparacion, boolean forzarError)
            throws SQLException {

        String sqlReparacion = "INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlActualizarMecanico = "UPDATE mecanicos SET reparaciones_completadas = reparaciones_completadas + 1 "
                                     + "WHERE id = ?";

        try (Connection con = ConexionBD.conectar()) {
            boolean autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false); // 1. Desactivamos autocommit para iniciar transacción

            try {
                // Operación 1: Insertar reparación y recuperar la clave generada
                int idGenerado;
                try (PreparedStatement ps1 = con.prepareStatement(sqlReparacion, Statement.RETURN_GENERATED_KEYS)) {
                    ps1.setString(1, reparacion.getMatricula());
                    ps1.setString(2, reparacion.getDescripcion());
                    ps1.setString(3, reparacion.getEstado());
                    ps1.setBigDecimal(4, reparacion.getCoste());
                    if (reparacion.getKilometros() == null) {
                        ps1.setNull(5, Types.INTEGER);
                    } else {
                        ps1.setInt(5, reparacion.getKilometros());
                    }
                    ps1.setString(6, reparacion.getFechaEntrada().toString());
                    ps1.setInt(7, reparacion.getIdMecanico());
                    ps1.executeUpdate();

                    try (ResultSet claves = ps1.getGeneratedKeys()) {
                        claves.next();
                        idGenerado = claves.getInt(1);
                        reparacion.setId(idGenerado);
                    }
                }

                // Simulación de caída entre la primera y la segunda operación
                if (forzarError) {
                    throw new SQLException("Fallo simulado tras insertar la reparación (prueba de rollback).");
                }

                // Operación 2: Incrementar el contador del mecánico responsable
                try (PreparedStatement ps2 = con.prepareStatement(sqlActualizarMecanico)) {
                    ps2.setInt(1, reparacion.getIdMecanico());
                    int filas = ps2.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("No existe el mecánico con id=" + reparacion.getIdMecanico());
                    }
                }

                con.commit(); // 2a. Todo correcto: confirmamos las dos operaciones
                return idGenerado;

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback(); // 2b. Fallo: deshacemos la primera operación para mantener consistencia
                } catch (SQLException exRollback) {
                    e.addSuppressed(exRollback);
                }
                throw e;
            } finally {
                con.setAutoCommit(autoCommitOriginal); // Restauramos el estado original de la conexión
            }
        }
    }
}
