package dao;

import conexion.ConexionBD;
import modelo.Mecanico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para la tabla {@code mecanicos} (Criterios f, g, h, i).
 * Todo el acceso SQL queda encapsulado aquí usando {@link PreparedStatement} y {@code try-with-resources}.
 */
public class MecanicoDAO {

    /**
     * Inserta un nuevo mecánico y asigna el ID autoincremental generado.
     *
     * @param m mecánico a insertar
     * @return clave primaria generada
     * @throws SQLException si falla la inserción
     */
    public int insertar(Mecanico m) throws SQLException {
        String sql = "INSERT INTO mecanicos (nombre, especialidad, telefono, reparaciones_completadas) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, m.getNombre());
            ps.setString(2, m.getEspecialidad());
            if (m.getTelefono() == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, m.getTelefono());
            }
            ps.setInt(4, m.getReparacionesCompletadas());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    m.setId(claves.getInt(1));
                }
            }
            return m.getId();
        }
    }

    /**
     * Lista todos los mecánicos ordenados por identificador.
     *
     * @return lista de mecánicos
     * @throws SQLException si falla la consulta
     */
    public List<Mecanico> listarTodos() throws SQLException {
        List<Mecanico> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, especialidad, telefono, reparaciones_completadas FROM mecanicos ORDER BY id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Busca un mecánico por su identificador.
     *
     * @param id clave primaria
     * @return {@link Optional} con el mecánico o vacío si no existe
     * @throws SQLException si falla la consulta
     */
    public Optional<Mecanico> buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, especialidad, telefono, reparaciones_completadas FROM mecanicos WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Cuenta el número total de mecánicos registrados.
     *
     * @return total de filas en {@code mecanicos}
     * @throws SQLException si falla la consulta
     */
    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM mecanicos";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    /** Mapea la fila actual del ResultSet a un objeto {@link Mecanico}. */
    static Mecanico mapear(ResultSet rs) throws SQLException {
        Mecanico m = new Mecanico();
        m.setId(rs.getInt("id"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecialidad(rs.getString("especialidad"));
        m.setTelefono(rs.getString("telefono")); // null si es NULL en BD
        m.setReparacionesCompletadas(rs.getInt("reparaciones_completadas"));
        return m;
    }
}
