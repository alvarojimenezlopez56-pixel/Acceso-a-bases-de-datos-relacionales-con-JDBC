# Acceso a Datos · RA2 · Álvaro Jiménez López

**Temática:** Taller Mecánico (PuntoJS)  
**Entorno:** JDK 25 / 26 · IntelliJ IDEA 2026.2 · SQLite 3.53.4 (embebido) / MariaDB 12.3 (cliente-servidor) · Driver `sqlite-jdbc 3.53.4.0`

---

### Ficha del Alumno y Proyecto

| Campo | Detalle |
| :--- | :--- |
| **Nombre y apellidos** | Álvaro Jiménez López |
| **Centro educativo** | IES Antonio Gala |
| **Empresa (FFEOE)** | PuntoJS |
| **Temática elegida** | **Gestión de Mecánicos y Reparaciones en Taller Mecánico** |
| **Módulo profesional** | 0486 · Acceso a Datos (Resultado de Aprendizaje 2 - JDBC) |
| **Gestor elegido y driver** | SQLite `3.53.4` · Driver `sqlite-jdbc-3.53.4.0.jar` (con `slf4j-api-2.0.17.jar`) |
| **URL del repositorio** | [GitHub - Acceso a bases de datos relacionales con JDBC](https://github.com/alvarojimenezlopez56-pixel/Acceso-a-bases-de-datos-relacionales-con-JDBC.git) |

---

## Cómo ejecutar el proyecto desde cero

1. **Requisitos previos:** JDK 17 o superior (probado con JDK 25/26). Los `.jar` del driver ya están incluidos en la carpeta `lib/`.
2. **En IntelliJ IDEA:**
   * Abre la carpeta `TallerMecanicoRA2` (`File` → `Open...`).
   * Verifica en `File` → `Project Structure` → `Modules` → `Dependencies` que los archivos de `lib/` (`sqlite-jdbc-3.53.4.0.jar` y `slf4j-api-2.0.17.jar`) están vinculados.
   * Comprueba en `Run` → `Edit Configurations` que el *Working directory* apunta a la raíz del proyecto para que localice `sql/` y `config.properties`.
   * Ejecuta `src/app/Main.java`.
3. **Opcionalmente desde terminal (PowerShell / CMD):**
   ```powershell
   javac --release 25 -encoding UTF-8 -d out -cp "lib\*" src\conexion\*.java src\modelo\*.java src\dao\*.java src\app\*.java
   java -cp "out;lib\*" app.Main
   ```
4. **Primera ejecución:** Elige la **opción 2** del menú (`Crear esquema y datos iniciales`) para generar `taller.db`, las tablas `mecanicos` y `reparaciones` y los datos de prueba. Si deseas usar MariaDB, copia `config.properties.example` como `config.properties` con tus credenciales locales (nunca subas `config.properties` a Git).

---

## a) Ventajas e inconvenientes de utilizar conectores

### ¿Qué es un conector (driver) y qué capa técnica asume?
Un **conector o driver JDBC** es una librería (normalmente un archivo `.jar`) proporcionada por el fabricante del SGBD o por la comunidad que implementa las interfaces estándar del paquete `java.sql` (`Connection`, `PreparedStatement`, `ResultSet`, etc.). Su papel técnico consiste en situarse como capa traductora intermedia entre la API estándar de Java y el protocolo binario o de red específico de cada base de datos:

`[ Aplicación Java (Taller) ]` → `[ API JDBC (java.sql) ]` → `[ Driver (.jar) ]` → `[ SGBD (SQLite / MariaDB) ]`

### Tabla comparativa: `sqlite-jdbc` frente a `mariadb-java-client`

| Criterio de comparación | `sqlite-jdbc` (SQLite) | `mariadb-java-client` (MariaDB) |
| :--- | :--- | :--- |
| **Tipo de driver (según clasificación JDBC)** | **Embebido autocontenido**: el `.jar` empaqueta la librería nativa C de SQLite y la carga en el mismo proceso Java. | **Tipo 4 (Protocolo nativo Java puro)**: traduce JDBC directamente al protocolo de red TCP de MariaDB sin librerías nativas. |
| **Arquitectura de red** | Local / Monoproceso: no usa red ni puertos; lee y escribe directamente sobre un fichero `.db` en disco. | Cliente-servidor (2 capas sobre TCP/IP, puerto `3306` por defecto); admite múltiples clientes en red local o Internet. |
| **Instalación y configuración** | Nula: basta añadir el `.jar` al classpath. La URL `jdbc:sqlite:taller.db` crea el fichero automáticamente. | Requiere instalar/levantar el servidor MariaDB, crear la BD con `CREATE DATABASE` y configurar usuario/contraseña en `config.properties`. |
| **Ventaja principal** | Portabilidad absoluta y cero mantenimiento de servidor: todo el taller viaja en un único fichero `.db`. | Alta concurrencia multiusuario, control granular de permisos por usuario y soporte completo de transacciones concurrentes (InnoDB). |
| **Desventaja principal** | Bloqueos de escritura ante múltiples usuarios simultáneos (`database is locked`) y ausencia de control de usuarios. | Mayor complejidad de despliegue y administración del servicio servidor y copias de seguridad. |
| **Soporte de procedimientos almacenados** | **No** soporta procedimientos almacenados ni `CallableStatement`. | **Sí** soporta procedimientos y funciones almacenadas (`IN`, `OUT`, `INOUT`) invocables con `CallableStatement`. |
| **Integridad referencial por defecto** | Desactivada por defecto en cada sesión; exige ejecutar `PRAGMA foreign_keys = ON`. | Activada de serie al usar el motor `InnoDB`. |

### Ventajas e inconvenientes aplicados al Taller Mecánico

**Ventajas:**
1. **Unificación del código del taller:** Gracias a JDBC, las clases `ReparacionDAO` y `MecanicoDAO` usan exactamente las mismas interfaces (`Connection`, `PreparedStatement`), permitiendo desarrollar el prototipo del taller en SQLite y migrar en el futuro a MariaDB si el taller abre varias sedes.
2. **Desacoplamiento de configuración:** Al delegar en el `DriverManager` y en `config.properties`, el mecánico o administrador puede cambiar de gestor sin recompilar el código Java de recepción de vehículos.
3. **Mantenimiento y seguridad delegados:** Al utilizar drivers oficiales desde Maven Central (`org.xerial` / `org.mariadb.jdbc`), heredamos correcciones de seguridad y compatibilidad con Java 25 sin tener que programar protocolos de red a bajo nivel.

**Inconvenientes:**
1. **Diferencias de dialecto SQL entre gestores:** Aunque el conector sea estándar, los scripts DDL del taller han tenido que duplicarse (`esquema_sqlite.sql` y `esquema_mariadb.sql`) porque el autoincremento (`AUTOINCREMENT` vs `AUTO_INCREMENT`), los tipos (`TEXT` vs `VARCHAR`) y las fechas difieren.
2. **El desfase objeto-relacional persiste:** El driver devuelve filas en un `ResultSet`, por lo que sigue siendo necesario programar a mano la traducción hacia los objetos `Reparacion` y `Mecanico` en el método `mapear()`.
3. **Gestión de dependencias externas:** Es obligatorio incluir el `.jar` correcto en `lib/` (y en el caso de `sqlite-jdbc`, acompañar también de `slf4j-api`), vigilando su compatibilidad con la versión del JDK.

---

## b) Gestores embebido e independiente

Se ha trabajado con un gestor embebido (**SQLite 3.53.4**) y un gestor cliente-servidor independiente (**MariaDB Server 12.3** con usuario limitado `taller_app`, nunca `root`):

![Cliente SQLite](evidencias/AD-2.b_sqlite.png)
![Cliente MariaDB](evidencias/AD-2.b_mariadb.png)

### Diferencias observadas al trabajar con ambos gestores
Al usar **SQLite**, la base de datos se crea instantáneamente como un simple archivo (`taller.db`) sin instalar ningún servicio ni autenticar usuarios, aunque tuvimos que activar explícitamente `PRAGMA foreign_keys = ON` en Java y evitar mantener transacciones abiertas desde DBeaver para no sufrir bloqueos (`database is locked`). En **MariaDB**, por el contrario, fue necesario levantar el servidor en el puerto `3306`, crear previamente la base de datos y un usuario sin privilegios de administrador (`taller_app`) mediante `sql/crear_bd_mariadb.sql`, pero a cambio ofrece acceso multiusuario simultáneo, tipos de datos estrictos (`DECIMAL`, `DATE`) y soporte de procedimientos almacenados.

---

## c) Conector idóneo

Para la aplicación del **Taller Mecánico PuntoJS** se ha elegido el conector **SQLite (`sqlite-jdbc-3.53.4.0.jar`)** acompañado de **`slf4j-api-2.0.17.jar`**, descargados desde la fuente oficial **Maven Central** (`org.xerial:sqlite-jdbc:3.53.4.0`). Se trata de una aplicación de escritorio orientada al puesto único de recepción de un taller pequeño/mediano, donde no hay concurrencia masiva de escrituras ni necesidad de procedimientos almacenados en servidor; por ello, un gestor embebido de configuración cero que almacena órdenes y mecánicos en un único fichero portable `.db` resulta la opción más idónea, rápida y fácil de mantener.

![Driver vinculado en IDE](evidencias/AD-2.c_ide_jar.png)

---

## d) Establecer la conexión

La apertura de conexiones está centralizada en [src/conexion/ConexionBD.java](src/conexion/ConexionBD.java), leyendo los parámetros externos desde `config.properties` (ignorado en [.gitignore](.gitignore)) o desde la variable de entorno `AD_DB_PASSWORD`. La plantilla segura sin credenciales reales se encuentra en [config.properties.example](config.properties.example).

* No se utiliza `Class.forName(...)`: JDBC 4 registra automáticamente el driver del `classpath`.
* Si es SQLite, cada conexión ejecuta automáticamente `PRAGMA foreign_keys = ON`.
* Ante cualquier error de conexión, se captura `SQLException` y se muestra únicamente `getErrorCode()` y `getSQLState()` sin filtrar nunca ni la URL, ni el usuario, ni la contraseña.

![Conexión correcta y metadatos](evidencias/AD-2.d_conexion.png)
![Fallo controlado seguro](evidencias/AD-2.d_error.png)

---

## e) Definir la estructura de la base de datos

El modelo relacional del taller consta de **dos tablas relacionadas 1:N**:

* **`mecanicos` (tabla padre):** almacena el personal del taller (`id` PK autoincremental, `nombre`, `especialidad` con `DEFAULT`, `telefono` opcional anulable y `reparaciones_completadas` con restricción `CHECK >= 0`).
* **`reparaciones` (tabla hija):** registra cada orden de trabajo (`id` PK autoincremental, `matricula`, `descripcion`, `estado` restringido por `CHECK IN ('PENDIENTE','EN_CURSO','FINALIZADA')`, `coste` decimal `>= 0`, `kilometros` entero opcional anulable, `fecha_entrada` y la clave foránea `id_mecanico` con `ON UPDATE CASCADE ON DELETE RESTRICT`).

Un mecánico puede tener asignadas muchas reparaciones (`1`), mientras que cada reparación pertenece a un único mecánico (`N`). Los scripts DDL y de carga inicial se encuentran en [sql/esquema_sqlite.sql](sql/esquema_sqlite.sql), [sql/esquema_mariadb.sql](sql/esquema_mariadb.sql) y [sql/datos_iniciales.sql](sql/datos_iniciales.sql), y se ejecutan directamente desde Java mediante [src/conexion/EjecutorScript.java](src/conexion/EjecutorScript.java).

![Estructura 1:N en DBeaver](evidencias/AD-2.e_estructura.png)
![Prueba de integridad referencial](evidencias/AD-2.e_integridad.png)

---

## f) Modificar el contenido de la base de datos

Todas las operaciones DML de escritura viven en [src/dao/ReparacionDAO.java](src/dao/ReparacionDAO.java) y [src/dao/MecanicoDAO.java](src/dao/MecanicoDAO.java), utilizando obligatoriamente `PreparedStatement` con marcadores `?` para prevenir inyecciones SQL y comprobando el número de filas afectadas mediante `executeUpdate()`:

```java
// INSERT recuperando clave autogenerada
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
}
```

```java
// UPDATE y DELETE comprobando filas afectadas
public boolean actualizarEstado(int id, String nuevoEstado) throws SQLException {
    String sql = "UPDATE reparaciones SET estado = ? WHERE id = ?";
    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, nuevoEstado);
        ps.setInt(2, id);
        return ps.executeUpdate() > 0;
    }
}
```

### Evidencias antes y después (INSERT, UPDATE, DELETE)

| Operación | Antes | Después |
| :--- | :--- | :--- |
| **INSERT** | ![Insert Antes](evidencias/AD-2.f_insert_antes.png) | ![Insert Después](evidencias/AD-2.f_insert_despues.png) |
| **UPDATE** | ![Update Antes](evidencias/AD-2.f_update_antes.png) | ![Update Después](evidencias/AD-2.f_update_despues.png) |
| **DELETE** | ![Delete Antes](evidencias/AD-2.f_delete_antes.png) | ![Delete Después](evidencias/AD-2.f_delete_despues.png) |

---

## g) Objetos para almacenar los resultados

Se han definido las clases POJO [src/modelo/Mecanico.java](src/modelo/Mecanico.java) y [src/modelo/Reparacion.java](src/modelo/Reparacion.java) con constructor vacío, constructor completo, getters, setters y `toString()`. Todo el paso de `ResultSet` a objeto se centraliza en el método `mapear(ResultSet rs)`, donde también se gestionan los valores nulos (`wasNull()` para `kilometros` y `null` para `telefono`).

### Tabla de correspondencia Tabla/Columna → Clase/Atributo

| Tabla BD | Columna BD | Tipo SQL | Clase Java | Atributo Java | Tipo Java / Método `ResultSet` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `mecanicos` | `id` | `INTEGER` / `INT` | `Mecanico` | `id` | `int` (`getInt`) |
| `mecanicos` | `nombre` | `TEXT` / `VARCHAR(80)` | `Mecanico` | `nombre` | `String` (`getString`) |
| `mecanicos` | `especialidad` | `TEXT` / `VARCHAR(50)` | `Mecanico` | `especialidad` | `String` (`getString`) |
| `mecanicos` | `telefono` | `TEXT` / `VARCHAR(20)` (NULL) | `Mecanico` | `telefono` | `String` (`getString`, devuelve `null`) |
| `mecanicos` | `reparaciones_completadas` | `INTEGER` / `INT` | `Mecanico` | `reparacionesCompletadas` | `int` (`getInt`) |
| `reparaciones` | `id` | `INTEGER` / `INT` | `Reparacion` | `id` | `int` (`getInt`) |
| `reparaciones` | `matricula` | `TEXT` / `VARCHAR(15)` | `Reparacion` | `matricula` | `String` (`getString`) |
| `reparaciones` | `descripcion` | `TEXT` / `VARCHAR(120)` | `Reparacion` | `descripcion` | `String` (`getString`) |
| `reparaciones` | `estado` | `TEXT` / `VARCHAR(20)` | `Reparacion` | `estado` | `String` (`getString`) |
| `reparaciones` | `coste` | `NUMERIC` / `DECIMAL(10,2)` | `Reparacion` | `coste` | `BigDecimal` (`getBigDecimal`) |
| `reparaciones` | `kilometros` | `INTEGER` / `INT` (NULL) | `Reparacion` | `kilometros` | `Integer` (`getInt` + `rs.wasNull()`) |
| `reparaciones` | `fecha_entrada` | `TEXT` / `DATE` | `Reparacion` | `fechaEntrada` | `LocalDate` (`LocalDate.parse(getString)`) |
| `reparaciones` | `id_mecanico` | `INTEGER` / `INT` (FK) | `Reparacion` | `idMecanico` | `int` (`getInt`) |

---

## h) Realizar consultas

En [src/dao/ReparacionDAO.java](src/dao/ReparacionDAO.java) se implementan las siguientes consultas sin mezclar nada de SQL en [Main.java](src/app/Main.java):

1. **General:** `listarTodos()` devuelve `List<Reparacion>`.
2. **Filtrada con parámetro (`?`):** `listarPorEstado(String estado)` filtra de forma segura por el estado elegido (en la prueba: `'PENDIENTE'`).
3. **Por clave primaria:** `buscarPorId(int id)` devuelve `Optional<Reparacion>` gestionando limpiamente el caso sin resultados (`id = 999`).
4. **Agregada (`COUNT` + `GROUP BY`):** `contarPorEstado()` devuelve un `Map<String, Integer>` con el total de reparaciones por estado.
5. **Con `JOIN`:** `listarConMecanico()` cruza `reparaciones` y `mecanicos` mostrando cada reparación junto al nombre de su mecánico asignado.

![Salida de consultas en consola](evidencias/AD-2.h_consultas.png)

---

## i) Liberar los recursos

Todos los accesos JDBC declaran `Connection`, `PreparedStatement` y `ResultSet` dentro de bloques `try-with-resources`, como se aprecia en [src/app/DemoRecursos.java](src/app/DemoRecursos.java):

```java
try (Connection con = ConexionBD.conectar();
     PreparedStatement ps = con.prepareStatement("SELECT id, matricula, estado FROM reparaciones");
     ResultSet rs = ps.executeQuery()) {
    // Uso de los resultados...
} // Cierre automático en orden inverso: rs -> ps -> con
```

### Explicación técnica
Para poder utilizarse dentro de un `try-with-resources`, los objetos `Connection`, `PreparedStatement` y `ResultSet` implementan la interfaz estándar `java.lang.AutoCloseable`. Al finalizar el bloque `try` (tanto de forma normal como ante una `SQLException`), Java invoca automáticamente su método `close()` en **orden inverso** al de declaración (primero el cursor `ResultSet`, después la sentencia `PreparedStatement` y finalmente la conexión `Connection`). Si olvidáramos cerrarlos en un servidor con **2.000 usuarios concurrentes**, las conexiones permanecerían retenidas hasta agotar el límite del gestor (`max_connections` en MariaDB) o provocarían bloqueos de fichero (`database is locked` en SQLite) y fugas graves de memoria y descriptores de sistema, colapsando la aplicación sin esperar al *Garbage Collector*.

![Comprobación de cierre de recursos](evidencias/AD-2.i_cierre.png)

---

## j) Gestionar transacciones

La clase [src/dao/TallerTransacciones.java](src/dao/TallerTransacciones.java) implementa `registrarReparacionYActualizarContador(Reparacion r, boolean forzarError)`, que ejecuta dos operaciones dependientes de forma atómica:
1. Inserta una reparación finalizada en `reparaciones` y recupera su ID autogenerado con `getGeneratedKeys()`.
2. Incrementa en 1 el campo `reparaciones_completadas` del mecánico asignado en `mecanicos`.

La transacción desactiva el modo automático con `con.setAutoCommit(false)`, confirma ambos cambios con `con.commit()` si todo tiene éxito, revierte cualquier cambio parcial con `con.rollback()` en el `catch` si ocurre un fallo entre ambas operaciones, y restaura en el `finally` el estado original de `autoCommit`.

### Reflexión sobre la importancia del `rollback()`
El `rollback()` es fundamental para preservar la **atomicidad** y consistencia de los datos ante fallos imprevistos (cortes de red, excepciones de validación o caídas del servidor). En nuestro taller, si la aplicación fallase justo después de registrar la reparación pero antes de sumar el trabajo al mecánico, sin `rollback()` la base de datos quedaría en un estado incoherente con estadísticas falsas. Al ejecutar `rollback()`, garantizamos la regla del "todo o nada": si una operación dependiente falla, la base de datos vuelve intacta al estado válido anterior.

![Transacción exitosa con commit](evidencias/AD-2.j_commit.png)
![Transacción fallida con rollback](evidencias/AD-2.j_rollback.png)

---

## Ampliación (Opcional): Procedimientos almacenados

Se han incluido los scripts de ampliación [sql/procedimientos_mariadb.sql](sql/procedimientos_mariadb.sql) y la clase [src/dao/ProcedimientosDAO.java](src/dao/ProcedimientosDAO.java) con `CallableStatement` (`sp_listar_por_estado` y `sp_contar_por_estado` con parámetro `OUT`). Al trabajar en esta entrega con **SQLite** como gestor principal, no es posible ejecutarlos directamente sobre este motor porque SQLite es una librería embebida que carece de lenguaje procedural en servidor y no soporta procedimientos almacenados; la opción 8 del menú detecta automáticamente el gestor y avisa de esta limitación.
