package conexion;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Fábrica de conexiones JDBC para el Taller Mecánico (Criterio d).
 *
 * <ul>
 *   <li>Lee la URL, usuario y contraseña desde {@code config.properties} (no subido a Git)
 *       o desde la variable de entorno {@code AD_DB_PASSWORD}.</li>
 *   <li>Si no existe {@code config.properties}, usa SQLite embebido con el fichero {@code taller.db}.</li>
 *   <li>No usa {@code Class.forName(...)}: desde JDBC 4 el DriverManager detecta el driver en el classpath.</li>
 *   <li>Muestra mensajes de error seguros sin exponer URLs, usuarios ni contraseñas.</li>
 * </ul>
 */
public final class ConexionBD {

    private static final Path FICHERO_CONFIG = Path.of("config.properties");
    private static final String URL_POR_DEFECTO = "jdbc:sqlite:taller.db";

    private static Properties configuracion;

    private ConexionBD() {
    }

    /**
     * Abre una nueva conexión con la base de datos configurada.
     * Quien la solicita debe cerrarla usando {@code try-with-resources}.
     *
     * @return conexión activa lista para usar
     * @throws SQLException si falla la conexión (con mensaje seguro)
     */
    public static Connection conectar() throws SQLException {
        Properties cfg = cargarConfiguracion();
        String url = cfg.getProperty("db.url", URL_POR_DEFECTO);
        String usuario = cfg.getProperty("db.user", "");
        String password = System.getenv("AD_DB_PASSWORD");
        if (password == null) {
            password = cfg.getProperty("db.password", "");
        }

        return conectarConParametros(url, usuario, password);
    }

    /**
     * Abre una conexión con los parámetros indicados (útil también para probar fallos controlados).
     *
     * @param url      URL JDBC del gestor
     * @param usuario  usuario de la base de datos (vacío en SQLite)
     * @param password contraseña del usuario
     * @return conexión abierta
     * @throws SQLException si falla la apertura de la conexión
     */
    public static Connection conectarConParametros(String url, String usuario, String password) throws SQLException {
        try {
            if (url.startsWith("jdbc:sqlite:")) {
                Connection con = DriverManager.getConnection(url);
                try {
                    activarClavesForaneasSqlite(con);
                } catch (SQLException e) {
                    con.close();
                    throw e;
                }
                return con;
            }
            return DriverManager.getConnection(url, usuario, password);
        } catch (SQLException e) {
            // Mensaje seguro: nunca se imprimen URL, usuario ni contraseña
            System.err.println("No se pudo establecer la conexión con la base de datos.");
            System.err.println("  Código de error: " + e.getErrorCode() + " | SQLState: " + e.getSQLState());
            throw new SQLException("No se pudo abrir la conexión con la base de datos.",
                    e.getSQLState(), e.getErrorCode(), e);
        }
    }

    /**
     * Indica el gestor configurado según el prefijo de la URL JDBC.
     *
     * @return {@code "sqlite"} o {@code "mariadb"}
     * @throws SQLException si la URL no corresponde a un gestor soportado
     */
    public static String tipoGestor() throws SQLException {
        String url = cargarConfiguracion().getProperty("db.url", URL_POR_DEFECTO);
        if (url.startsWith("jdbc:sqlite:")) {
            return "sqlite";
        }
        if (url.startsWith("jdbc:mariadb:")) {
            return "mariadb";
        }
        throw new SQLException("Gestor no soportado: revisa db.url en config.properties");
    }

    // En SQLite las claves foráneas vienen desactivadas por defecto: deben activarse en cada conexión.
    private static void activarClavesForaneasSqlite(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
    }

    private static synchronized Properties cargarConfiguracion() throws SQLException {
        if (configuracion == null) {
            Properties p = new Properties();
            if (Files.exists(FICHERO_CONFIG)) {
                try (InputStream in = Files.newInputStream(FICHERO_CONFIG)) {
                    p.load(in);
                } catch (IOException e) {
                    throw new SQLException("No se pudo leer el fichero de configuración.", e);
                }
            }
            configuracion = p;
        }
        return configuracion;
    }
}
