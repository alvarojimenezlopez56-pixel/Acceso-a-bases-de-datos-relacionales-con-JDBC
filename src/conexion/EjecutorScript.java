package conexion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Ejecuta scripts SQL sencillos (.sql) desde Java (Criterio e).
 * Separa las sentencias por ';' e ignora las líneas de comentario que empiezan por '--'.
 */
public final class EjecutorScript {

    private EjecutorScript() {
    }

    /**
     * Lee un fichero .sql y ejecuta todas sus sentencias sobre la conexión dada.
     *
     * @param con    conexión JDBC abierta
     * @param script ruta del archivo .sql
     * @return número total de sentencias ejecutadas
     * @throws IOException  si no se puede leer el fichero
     * @throws SQLException si falla la ejecución de alguna sentencia SQL
     */
    public static int ejecutar(Connection con, Path script) throws IOException, SQLException {
        StringBuilder sql = new StringBuilder();
        for (String linea : Files.readAllLines(script, StandardCharsets.UTF_8)) {
            if (!linea.trim().startsWith("--")) {
                sql.append(linea).append('\n');
            }
        }

        int ejecutadas = 0;
        try (Statement st = con.createStatement()) {
            for (String sentencia : sql.toString().split(";")) {
                String limpia = sentencia.trim();
                if (!limpia.isEmpty()) {
                    st.execute(limpia);
                    ejecutadas++;
                }
            }
        }
        return ejecutadas;
    }
}
