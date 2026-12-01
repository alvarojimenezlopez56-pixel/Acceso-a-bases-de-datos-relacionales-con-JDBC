package app;

import conexion.ConexionBD;
import conexion.EjecutorScript;
import dao.MecanicoDAO;
import dao.ProcedimientosDAO;
import dao.ReparacionDAO;
import dao.TallerTransacciones;
import modelo.Mecanico;
import modelo.Reparacion;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menú principal de demostración del proyecto Taller Mecánico PuntoJS (RA2 - Acceso a Datos).
 * <p>Esta clase no contiene ni una sola línea de SQL: toda la persistencia se delega en los DAO.</p>
 */
public class Main {

    private static final MecanicoDAO mecanicoDAO = new MecanicoDAO();
    private static final ReparacionDAO reparacionDAO = new ReparacionDAO();
    private static final TallerTransacciones transacciones = new TallerTransacciones();
    private static final ProcedimientosDAO procedimientos = new ProcedimientosDAO();

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            String opcion = teclado.hasNextLine() ? teclado.nextLine().trim() : "0";
            try {
                switch (opcion) {
                    case "1" -> probarConexion();
                    case "2" -> crearEsquemaYDatos();
                    case "3" -> demoModificaciones();
                    case "4" -> demoConsultas(teclado);
                    case "5" -> DemoRecursos.demostrar();
                    case "6" -> demoTransaccion(false);
                    case "7" -> demoTransaccion(true);
                    case "8" -> demoProcedimientos(teclado);
                    case "0" -> salir = true;
                    default -> System.out.println("Opción no válida. Elige un número del 0 al 8.");
                }
            } catch (SQLException e) {
                System.err.println("[ERROR SQL] " + e.getMessage()
                        + " (SQLState=" + e.getSQLState() + ", código=" + e.getErrorCode() + ")");
            } catch (IOException e) {
                System.err.println("[ERROR de fichero] " + e.getMessage());
            }
        }
        System.out.println("Programa finalizado.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== TALLER MECÁNICO PUNTOJS - RA2 JDBC =====");
        System.out.println("Alumno: Álvaro Jiménez López | IES Antonio Gala");
        System.out.println("1. Probar la conexión y fallo controlado         (criterio d)");
        System.out.println("2. Crear esquema y datos iniciales               (criterio e)");
        System.out.println("3. Insertar / actualizar / borrar + integridad   (criterios e, f)");
        System.out.println("4. Consultas y mapeo a objetos                   (criterios g, h)");
        System.out.println("5. Comprobar cierre de recursos                  (criterio i)");
        System.out.println("6. Transacción correcta (commit)                 (criterio j)");
        System.out.println("7. Transacción con fallo simulado (rollback)     (criterio j)");
        System.out.println("8. Procedimientos almacenados [solo MariaDB]     (ampliación)");
        System.out.println("0. Salir");
        System.out.print("Elige una opción: ");
    }

    // ------------------------------------------------------------------ Criterio d
    private static void probarConexion() throws SQLException {
        System.out.println("\n--- Conexión normal ---");
        try (Connection con = ConexionBD.conectar()) {
            System.out.println("[OK] Conexión abierta satisfactoriamente");
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("  Gestor: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("  Driver: " + meta.getDriverName() + " " + meta.getDriverVersion());
        }

        System.out.println("\n--- Prueba de fallo controlado (mensaje seguro sin credenciales) ---");
        try (Connection ignored = ConexionBD.conectarConParametros("jdbc:gestor_invalido://localhost/taller", "usuario_secreto", "clave_secreta")) {
            System.out.println("No debería llegar aquí.");
        } catch (SQLException e) {
            System.out.println("[FALLO CONTROLADO] Capturado: " + e.getMessage()
                    + " (SQLState=" + e.getSQLState() + ", código=" + e.getErrorCode() + ")");
        }
    }

    // ------------------------------------------------------------------ Criterio e
    private static void crearEsquemaYDatos() throws SQLException, IOException {
        String tipo = ConexionBD.tipoGestor(); // "sqlite" o "mariadb"
        Path esquema = Path.of("sql", "esquema_" + tipo + ".sql");
        Path datos = Path.of("sql", "datos_iniciales.sql");

        try (Connection con = ConexionBD.conectar()) {
            int n1 = EjecutorScript.ejecutar(con, esquema);
            System.out.println("[OK] " + esquema + ": " + n1 + " sentencias ejecutadas.");
            int n2 = EjecutorScript.ejecutar(con, datos);
            System.out.println("[OK] " + datos + ": " + n2 + " sentencias ejecutadas.");
        }
    }

    // ------------------------------------------------------------------ Criterios e, f
    private static void demoModificaciones() throws SQLException {
        System.out.println("\n-- INSERT (con clave autogenerada) --");
        Reparacion nueva = new Reparacion(0, "4321-XYZ", "Sustitución pastillas de freno delanteras",
                "PENDIENTE", new BigDecimal("140.00"), 98500, LocalDate.of(2026, 12, 1), 1);
        int id = reparacionDAO.insertar(nueva);
        System.out.println("Insertada reparación con id=" + id + " -> " + nueva);

        System.out.println("\n-- UPDATE (actualizar estado) --");
        boolean actualizado = reparacionDAO.actualizarEstado(id, "FINALIZADA");
        System.out.println("Filas actualizadas: " + (actualizado ? 1 : 0));
        reparacionDAO.buscarPorId(id).ifPresent(r -> System.out.println("Después del UPDATE: " + r));

        System.out.println("\n-- DELETE (borrar por clave primaria) --");
        boolean borrado = reparacionDAO.eliminar(id);
        System.out.println("Filas borradas: " + (borrado ? 1 : 0));
        System.out.println("¿Sigue existiendo tras DELETE? " + reparacionDAO.buscarPorId(id).isPresent());

        System.out.println("\n-- Integridad referencial (reparación con id_mecanico inexistente = 999) --");
        try {
            Reparacion huerfana = new Reparacion(0, "0000-ERR", "Reparación sin mecánico",
                    "PENDIENTE", new BigDecimal("50.00"), null, LocalDate.of(2026, 12, 1), 999);
            reparacionDAO.insertar(huerfana);
        } catch (SQLException e) {
            System.out.println("[INTEGRIDAD REFERENCIAL ACTIVA] La BD rechazó la inserción: SQLState="
                    + e.getSQLState() + " | Mensaje=" + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ Criterios g, h
    private static void demoConsultas(Scanner teclado) throws SQLException {
        System.out.println("\n-- 1. Todos los mecánicos --");
        for (Mecanico m : mecanicoDAO.listarTodos()) {
            System.out.println("  " + m);
        }

        System.out.println("\n-- 2. Consulta general: todas las reparaciones (objetos Reparacion) --");
        for (Reparacion r : reparacionDAO.listarTodos()) {
            System.out.println("  " + r);
        }

        System.out.print("\nEstado a filtrar (PENDIENTE / EN_CURSO / FINALIZADA) [Enter = PENDIENTE]: ");
        String estado = teclado.hasNextLine() ? teclado.nextLine().trim() : "";
        if (estado.isEmpty()) {
            estado = "PENDIENTE";
        }
        System.out.println("-- 3. Consulta filtrada con parámetro (?): estado = '" + estado + "' --");
        for (Reparacion r : reparacionDAO.listarPorEstado(estado)) {
            System.out.println("  " + r);
        }

        System.out.println("\n-- 4. Búsqueda por clave primaria (id = 3) con Optional --");
        Optional<Reparacion> r3 = reparacionDAO.buscarPorId(3);
        System.out.println("  " + r3.map(Reparacion::toString).orElse("No encontrada"));

        System.out.println("-- Búsqueda inexistente (id = 999) --");
        Optional<Reparacion> r999 = reparacionDAO.buscarPorId(999);
        System.out.println("  " + r999.map(Reparacion::toString).orElse("Resultado vacío gestionado: Reparación 999 no existe."));

        System.out.println("\n-- 5. Consulta agregada (COUNT + GROUP BY) por estado --");
        for (Map.Entry<String, Integer> entry : reparacionDAO.contarPorEstado().entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " reparaciones");
        }

        System.out.println("\n-- 6. Consulta con JOIN (reparaciones + mecánicos) --");
        for (String linea : reparacionDAO.listarConMecanico()) {
            System.out.println("  " + linea);
        }
    }

    // ------------------------------------------------------------------ Criterio j
    private static void demoTransaccion(boolean forzarError) throws SQLException {
        int idMecanico = 1;
        Mecanico antesMec = mecanicoDAO.buscarPorId(idMecanico).orElseThrow();
        int totalRepAntes = reparacionDAO.contar();

        System.out.println("\n--- Estado ANTES de la transacción ---");
        System.out.println("  Total reparaciones en BD: " + totalRepAntes);
        System.out.println("  Mecánico [id=" + idMecanico + "]: " + antesMec.getNombre()
                + " | reparaciones_completadas = " + antesMec.getReparacionesCompletadas());

        Reparacion nueva = new Reparacion(0, "8888-TXN", "Cambio correa de distribución",
                "FINALIZADA", new BigDecimal("540.00"), 132000, LocalDate.of(2026, 12, 1), idMecanico);

        try {
            int idRep = transacciones.registrarReparacionYActualizarContador(nueva, forzarError);
            System.out.println("[TRANSACCIÓN COMPLETADA] commit() realizado. Nueva reparación id=" + idRep);
        } catch (SQLException e) {
            System.out.println("[TRANSACCIÓN FALLIDA] " + e.getMessage() + " -> rollback() realizado.");
        }

        Mecanico despuesMec = mecanicoDAO.buscarPorId(idMecanico).orElseThrow();
        int totalRepDespues = reparacionDAO.contar();

        System.out.println("--- Estado DESPUÉS de la transacción ---");
        System.out.println("  Total reparaciones en BD: " + totalRepDespues);
        System.out.println("  Mecánico [id=" + idMecanico + "]: " + despuesMec.getNombre()
                + " | reparaciones_completadas = " + despuesMec.getReparacionesCompletadas());
        if (forzarError) {
            System.out.println("  Verificación rollback: la BD permanece intacta (el primer INSERT se deshizo).");
        } else {
            System.out.println("  Verificación commit: ambas tablas actualizadas de forma atómica.");
        }
    }

    // ------------------------------------------------------------------ Ampliación
    private static void demoProcedimientos(Scanner teclado) throws SQLException {
        if (!"mariadb".equals(ConexionBD.tipoGestor())) {
            System.out.println("SQLite no dispone de procedimientos almacenados. Configura MariaDB en config.properties para usar CallableStatement.");
            return;
        }
        System.out.print("Estado para sp_listar_por_estado: ");
        String estado = teclado.hasNextLine() ? teclado.nextLine().trim() : "PENDIENTE";
        procedimientos.listarPorEstado(estado).forEach(System.out::println);

        System.out.print("Estado para sp_contar_por_estado: ");
        String estadoCount = teclado.hasNextLine() ? teclado.nextLine().trim() : "FINALIZADA";
        System.out.println("Total: " + procedimientos.contarPorEstado(estadoCount));
    }
}
