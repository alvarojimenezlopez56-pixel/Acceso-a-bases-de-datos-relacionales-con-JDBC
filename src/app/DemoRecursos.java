package app;

import conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Demostración de liberación de recursos JDBC (Criterio i).
 * Comprueba que {@link Connection}, {@link PreparedStatement} y {@link ResultSet}
 * permanecen abiertos dentro del bloque {@code try-with-resources} y se cierran
 * automáticamente en orden inverso al salir del bloque.
 */
public final class DemoRecursos {

    private DemoRecursos() {
    }

    public static void demostrar() throws SQLException {
        Connection conRef = null;
        PreparedStatement psRef = null;
        ResultSet rsRef = null;

        String sql = "SELECT id, matricula, estado FROM reparaciones";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            conRef = con;
            psRef = ps;
            rsRef = rs;

            System.out.println("DENTRO del bloque try-with-resources:");
            System.out.println("  Connection cerrada?        " + con.isClosed());
            System.out.println("  PreparedStatement cerrado? " + ps.isClosed());
            System.out.println("  ResultSet cerrado?         " + rs.isClosed());
        }

        System.out.println("FUERA del bloque (cerrados automáticamente en orden inverso: ResultSet -> PreparedStatement -> Connection):");
        System.out.println("  Connection cerrada?        " + conRef.isClosed());
        System.out.println("  PreparedStatement cerrado? " + psRef.isClosed());
        System.out.println("  ResultSet cerrado?         " + rsRef.isClosed());
    }
}
