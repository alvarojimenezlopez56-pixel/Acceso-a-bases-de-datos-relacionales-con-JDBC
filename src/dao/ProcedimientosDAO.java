package dao;

import conexion.ConexionBD;
import modelo.Reparacion;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * AMPLIACIÓN (solo MariaDB): llamada a procedimientos almacenados con {@link CallableStatement}.
 * SQLite no dispone de procedimientos almacenados.
 */
public class ProcedimientosDAO {

    /**
     * Invoca {@code sp_listar_por_estado(IN p_estado)} y mapea las filas devueltas.
     *
     * @param estado estado a filtrar
     * @return lista de reparaciones
     * @throws SQLException si falla la llamada
     */
    public List<Reparacion> listarPorEstado(String estado) throws SQLException {
        List<Reparacion> lista = new ArrayList<>();
        String llamada = "{call sp_listar_por_estado(?)}";

        try (Connection con = ConexionBD.conectar();
             CallableStatement cs = con.prepareCall(llamada)) {

            cs.setString(1, estado);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(ReparacionDAO.mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Invoca {@code sp_contar_por_estado(IN p_estado, OUT p_total)} con parámetro de salida.
     *
     * @param estado estado a contar
     * @return total de reparaciones en ese estado
     * @throws SQLException si falla la llamada
     */
    public int contarPorEstado(String estado) throws SQLException {
        String llamada = "{call sp_contar_por_estado(?, ?)}";

        try (Connection con = ConexionBD.conectar();
             CallableStatement cs = con.prepareCall(llamada)) {

            cs.setString(1, estado);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2);
        }
    }
}
