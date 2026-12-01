package dao;

import conexion.ConexionBD;
import modelo.Reparacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO para la tabla {@code reparaciones} (Criterios f, g, h, i).
 * <ul>
 *   <li>Criterio f: {@link #insertar}, {@link #actualizarEstado}, {@link #eliminar}.</li>
 *   <li>Criterio g: método único {@link #mapear(ResultSet)} con gestión de valores nulos ({@code wasNull()}).</li>
 *   <li>Criterio h: consultas general, filtrada, por clave primaria, agregada y con JOIN.</li>
 *   <li>Criterio i: todos los recursos JDBC en bloques {@code try-with-resources}.</li>
 * </ul>
 */
public class ReparacionDAO {

    // ---------------------------------------------------------------- Criterio f: modificaciones

    /**
     * Inserta una nueva reparación usando {@link PreparedStatement} y recupera el ID autogenerado.
     *
     * @param r reparación a registrar
     * @return clave primaria generada por la BD
     * @throws SQLException si falla la inserción o se viola una restricción (CHECK / FK)
     */
    public int insertar(Reparacion r) throws SQLException {
        String sql = "INSERT INTO reparaciones (matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, r.getMatricula());
            ps.setString(2, r.getDescripcion());
            ps.setString(3, r.getEstado());
            ps.setBigDecimal(4, r.getCoste());
            if (r.getKilometros() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, r.getKilometros());
            }
            ps.setString(6, r.getFechaEntrada().toString());
            ps.setInt(7, r.getIdMecanico());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    r.setId(claves.getInt(1));
                }
            }
            return r.getId();
        }
    }

    /**
     * Actualiza el estado de una reparación existente.
     *
     * @param id          identificador de la reparación
     * @param nuevoEstado nuevo estado ('PENDIENTE', 'EN_CURSO' o 'FINALIZADA')
     * @return {@code true} si existía la fila y fue modificada
     * @throws SQLException si falla la actualización
     */
    public boolean actualizarEstado(int id, String nuevoEstado) throws SQLException {
        String sql = "UPDATE reparaciones SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina una reparación por su clave primaria.
     *
     * @param id identificador de la reparación
     * @return {@code true} si se eliminó alguna fila
     * @throws SQLException si falla el borrado
     */
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM reparaciones WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------------------------------------------------------------- Criterio h: consultas

    /**
     * Consulta general: obtiene todas las reparaciones ordenadas por ID.
     *
     * @return lista completa de reparaciones
     * @throws SQLException si falla la consulta
     */
    public List<Reparacion> listarTodos() throws SQLException {
        List<Reparacion> lista = new ArrayList<>();
        String sql = "SELECT id, matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico "
                   + "FROM reparaciones ORDER BY id";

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
     * Consulta filtrada con parámetro {@code ?}: busca reparaciones según su estado.
     *
     * @param estado estado a filtrar (ej. "PENDIENTE")
     * @return lista de reparaciones que coinciden
     * @throws SQLException si falla la consulta
     */
    public List<Reparacion> listarPorEstado(String estado) throws SQLException {
        List<Reparacion> lista = new ArrayList<>();
        String sql = "SELECT id, matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico "
                   + "FROM reparaciones WHERE estado = ? ORDER BY fecha_entrada, id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Búsqueda por clave primaria devolviendo {@link Optional} para gestionar resultados vacíos.
     *
     * @param id clave primaria
     * @return {@link Optional} con la reparación si existe
     * @throws SQLException si falla la consulta
     */
    public Optional<Reparacion> buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, matricula, descripcion, estado, coste, kilometros, fecha_entrada, id_mecanico "
                   + "FROM reparaciones WHERE id = ?";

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
     * Consulta agregada con {@code COUNT(*)} y {@code GROUP BY}: cuántas reparaciones hay en cada estado.
     *
     * @return mapa ordenado estado -> número de reparaciones
     * @throws SQLException si falla la consulta
     */
    public Map<String, Integer> contarPorEstado() throws SQLException {
        Map<String, Integer> resumen = new LinkedHashMap<>();
        String sql = "SELECT estado, COUNT(*) AS total FROM reparaciones GROUP BY estado ORDER BY estado";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resumen.put(rs.getString("estado"), rs.getInt("total"));
            }
        }
        return resumen;
    }

    /**
     * Consulta con {@code JOIN} combinando {@code reparaciones} y {@code mecanicos}.
     *
     * @return líneas descriptivas con la matrícula, trabajo, estado y nombre del mecánico asignado
     * @throws SQLException si falla la consulta
     */
    public List<String> listarConMecanico() throws SQLException {
        List<String> lineas = new ArrayList<>();
        String sql = "SELECT r.matricula, r.descripcion, r.estado, r.coste, m.nombre AS mecanico "
                   + "FROM reparaciones r JOIN mecanicos m ON r.id_mecanico = m.id "
                   + "ORDER BY m.nombre, r.id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lineas.add(rs.getString("matricula") + " - " + rs.getString("descripcion")
                        + " [" + rs.getString("estado") + ", " + rs.getBigDecimal("coste") + " EUR] -> Mecánico: "
                        + rs.getString("mecanico"));
            }
        }
        return lineas;
    }

    /**
     * Cuenta el total de reparaciones almacenadas.
     *
     * @return número total de filas en {@code reparaciones}
     * @throws SQLException si falla la consulta
     */
    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reparaciones";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    // ---------------------------------------------------------------- Criterio g: mapeo único

    /**
     * Convierte la fila actual del {@link ResultSet} en un objeto {@link Reparacion}.
     * Gestiona explícitamente el posible valor {@code NULL} en {@code kilometros} con {@code wasNull()}.
     */
    static Reparacion mapear(ResultSet rs) throws SQLException {
        Reparacion r = new Reparacion();
        r.setId(rs.getInt("id"));
        r.setMatricula(rs.getString("matricula"));
        r.setDescripcion(rs.getString("descripcion"));
        r.setEstado(rs.getString("estado"));
        r.setCoste(rs.getBigDecimal("coste"));

        int km = rs.getInt("kilometros");
        r.setKilometros(rs.wasNull() ? null : km);

        r.setFechaEntrada(LocalDate.parse(rs.getString("fecha_entrada")));
        r.setIdMecanico(rs.getInt("id_mecanico"));
        return r;
    }
}
