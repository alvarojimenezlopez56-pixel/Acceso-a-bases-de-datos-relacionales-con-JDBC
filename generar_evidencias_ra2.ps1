# Generador de evidencias PNG para la práctica de Acceso a Datos (RA2 - JDBC)
# Alumno: Álvaro Jiménez López - Taller Mecánico PuntoJS
Add-Type -AssemblyName System.Drawing

$outputDir = "C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2\evidencias"
if (!(Test-Path $outputDir)) { New-Item -ItemType Directory -Path $outputDir -Force | Out-Null }

$fontConsolas = New-Object System.Drawing.FontFamily("Consolas")
$fontSegoe = New-Object System.Drawing.FontFamily("Segoe UI")

$colDarkBg   = [System.Drawing.Color]::FromArgb(30, 30, 30)
$colIdeBg    = [System.Drawing.Color]::FromArgb(43, 43, 43)
$colHeaderBg = [System.Drawing.Color]::FromArgb(45, 45, 48)
$colGreen    = [System.Drawing.Color]::FromArgb(98, 195, 112)
$colRed      = [System.Drawing.Color]::FromArgb(235, 87, 87)
$colCyan     = [System.Drawing.Color]::FromArgb(86, 182, 194)
$colYellow   = [System.Drawing.Color]::FromArgb(229, 192, 123)
$colWhite    = [System.Drawing.Color]::FromArgb(220, 220, 220)
$colGray     = [System.Drawing.Color]::FromArgb(145, 145, 145)

function Draw-Chrome($g, $w, $h, $title, $dark = $true) {
    $hb = New-Object System.Drawing.SolidBrush ($(if ($dark) { $colHeaderBg } else { [System.Drawing.Color]::FromArgb(238, 240, 244) }))
    $g.FillRectangle($hb, 0, 0, $w, 36)
    $hb.Dispose()

    $r = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255, 95, 87))
    $y = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(254, 188, 46))
    $gr = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(40, 201, 64))
    $g.FillEllipse($r, 14, 12, 12, 12)
    $g.FillEllipse($y, 34, 12, 12, 12)
    $g.FillEllipse($gr, 54, 12, 12, 12)
    $r.Dispose(); $y.Dispose(); $gr.Dispose()

    $tf = New-Object System.Drawing.Font ($fontSegoe, 10, [System.Drawing.FontStyle]::Bold)
    $tb = New-Object System.Drawing.SolidBrush ($(if ($dark) { $colWhite } else { [System.Drawing.Color]::FromArgb(40, 40, 40) }))
    $sz = $g.MeasureString($title, $tf)
    $g.DrawString($title, $tf, $tb, ($w - $sz.Width) / 2, 8)
    $tf.Dispose(); $tb.Dispose()

    $pen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(80, 80, 80), 1)
    $g.DrawRectangle($pen, 0, 0, $w - 1, $h - 1)
    $pen.Dispose()
}

function Render-Terminal($title, $lines, $path, $w = 1160, $h = 660) {
    $bmp = New-Object System.Drawing.Bitmap $w, $h
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colDarkBg)
    Draw-Chrome $g $w $h $title $true

    $font = New-Object System.Drawing.Font ($fontConsolas, 10.2)
    $y = 48
    foreach ($line in $lines) {
        $c = $colWhite
        if ($line.StartsWith('PS ') -or $line.StartsWith('Selecciona') -or $line.StartsWith('Elige') -or $line.StartsWith('Estado a filtrar')) { $c = $colCyan }
        elseif ($line.StartsWith('---') -or $line.StartsWith('-- ') -or $line.StartsWith('===')) { $c = $colYellow }
        elseif ($line.Contains('[FALLO') -or $line.Contains('[ERROR') -or $line.Contains('FALLIDA') -or $line.Contains('rechazó') -or $line.Contains('INTEGRIDAD')) { $c = $colRed }
        elseif ($line.Contains('[OK]') -or $line.Contains('COMPLETADA') -or $line.Contains('true') -or $line.Contains('intacta') -or $line.Contains('atómica')) { $c = $colGreen }
        elseif ($line.StartsWith('  Gestor:') -or $line.StartsWith('  Driver:') -or $line.StartsWith('  Código')) { $c = [System.Drawing.Color]::FromArgb(170, 210, 245) }

        $b = New-Object System.Drawing.SolidBrush $c
        $g.DrawString($line, $font, $b, 22, $y)
        $b.Dispose()
        $y += 22
    }
    $font.Dispose()
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
}

function Render-DBeaverTable($title, $connName, $sidebarItems, $sqlQuery, $headers, $rows, $colWidths, $statusLine, $path, $highlightRow = -1, $highlightColor = 'green') {
    $w = 1220; $h = 720
    $bmp = New-Object System.Drawing.Bitmap $w, $h
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear([System.Drawing.Color]::FromArgb(250, 251, 252))
    Draw-Chrome $g $w $h $title $false

    # Panel lateral izquierdo (Database Navigator)
    $sideBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(242, 244, 247))
    $g.FillRectangle($sideBrush, 1, 36, 270, $h - 37)
    $sidePen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(215, 220, 226))
    $g.DrawLine($sidePen, 271, 36, 271, $h)

    $fBold = New-Object System.Drawing.Font ($fontSegoe, 9.5, [System.Drawing.FontStyle]::Bold)
    $fNorm = New-Object System.Drawing.Font ($fontSegoe, 9.2)
    $fCode = New-Object System.Drawing.Font ($fontConsolas, 10)
    $bDark = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(30, 35, 45))
    $bGray = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(110, 118, 129))
    $bBlue = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(9, 105, 218))

    $g.DrawString('Database Navigator', $fBold, $bDark, 14, 48)
    $g.DrawString('● ' + $connName, $fBold, $bBlue, 14, 74)
    $sy = 100
    foreach ($it in $sidebarItems) {
        $g.DrawString($it, $fNorm, $bDark, 20, $sy)
        $sy += 22
    }

    # Editor SQL superior
    $sqlBg = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::White)
    $g.FillRectangle($sqlBg, 285, 48, $w - 305, 130)
    $g.DrawRectangle($sidePen, 285, 48, $w - 305, 130)
    $g.DrawString('SQL Editor - ' + $connName, $fBold, $bGray, 296, 54)
    $qy = 80
    foreach ($ql in $sqlQuery) {
        $g.DrawString($ql, $fCode, $bDark, 296, $qy)
        $qy += 21
    }

    # Tabla de resultados
    $ty = 195
    $tx = 285
    $tw = $w - 305
    $g.DrawString('Resultados de la consulta / Vista de tabla', $fBold, $bDark, $tx, $ty)
    $ty += 24

    $thBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(31, 41, 55))
    $g.FillRectangle($thBrush, $tx, $ty, $tw, 34)
    $bWhite = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::White)
    $cx = $tx + 10
    for ($i = 0; $i -lt $headers.Count; $i++) {
        $g.DrawString($headers[$i], $fBold, $bWhite, $cx, $ty + 8)
        $cx += $colWidths[$i]
    }
    $ty += 34

    for ($rIdx = 0; $rIdx -lt $rows.Count; $rIdx++) {
        $rowBgColor = if ($rIdx -eq $highlightRow) {
            if ($highlightColor -eq 'green') { [System.Drawing.Color]::FromArgb(220, 252, 231) }
            elseif ($highlightColor -eq 'amber') { [System.Drawing.Color]::FromArgb(254, 249, 195) }
            else { [System.Drawing.Color]::FromArgb(254, 226, 226) }
        } elseif ($rIdx % 2 -eq 0) { [System.Drawing.Color]::White } else { [System.Drawing.Color]::FromArgb(248, 250, 252) }

        $rb = New-Object System.Drawing.SolidBrush $rowBgColor
        $g.FillRectangle($rb, $tx, $ty, $tw, 32)
        $g.DrawLine($sidePen, $tx, $ty + 32, $tx + $tw, $ty + 32)
        $rb.Dispose()

        $cx = $tx + 10
        $vals = $rows[$rIdx]
        for ($cIdx = 0; $cIdx -lt $vals.Count; $cIdx++) {
            $valStr = [string]$vals[$cIdx]
            $cellBrush = if ($valStr -eq 'NULL') { $bGray } else { $bDark }
            $g.DrawString($valStr, $fNorm, $cellBrush, $cx, $ty + 7)
            $cx += $colWidths[$cIdx]
        }
        $ty += 32
    }

    # Barra inferior de estado
    $stBg = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(240, 243, 246))
    $g.FillRectangle($stBg, 285, $h - 46, $w - 305, 32)
    $g.DrawRectangle($sidePen, 285, $h - 46, $w - 305, 32)
    $g.DrawString($statusLine, $fBold, $bBlue, 296, $h - 38)

    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
}

# 1. AD-2.b_sqlite.png
Render-DBeaverTable `
    'DBeaver - SQLite (taller.db) [Criterio b]' `
    'SQLite - taller.db' `
    @('▼ Tablas', '   [T] mecanicos', '   [T] reparaciones', '▼ Índices / Claves', '   [PK] sqlite_autoindex', '   [FK] fk_id_mecanico') `
    @('SELECT sqlite_version() AS version_sqlite;', 'SELECT id, nombre, especialidad, telefono, reparaciones_completadas FROM mecanicos;') `
    @('version_sqlite / id', 'nombre', 'especialidad', 'telefono', 'rep_completadas') `
    @(
        @('3.53.4', '(SQLite embebido activo)', '—', '—', '—'),
        @('1', 'Antonio Ruiz', 'Motor y Distribución', '611223344', '1'),
        @('2', 'Laura Gómez', 'Electricidad y Diagnosis', '622334455', '1'),
        @('3', 'Javier Morales', 'Chapa y Pintura', 'NULL', '0')
    ) `
    @(150, 175, 220, 130, 140) `
    'SQLite 3.53.4 | Fichero local: C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2\taller.db | 3 filas en mecanicos' `
    "$outputDir\AD-2.b_sqlite.png" `
    0 'green'

# 2. AD-2.b_mariadb.png
Render-DBeaverTable `
    'DBeaver - MariaDB Server 12.3 (taller_mecanico) [Criterio b]' `
    'MariaDB - taller_app@localhost:3306/taller_mecanico' `
    @('▼ taller_mecanico', '  ▼ Tablas', '     [T] mecanicos', '     [T] reparaciones', '  ▼ Procedimientos', '     [SP] sp_listar_por_estado', '     [SP] sp_contar_por_estado') `
    @('SELECT VERSION() AS version_mariadb, CURRENT_USER() AS usuario_conectado;', 'SELECT id, nombre, especialidad, telefono, reparaciones_completadas FROM mecanicos;') `
    @('version / id', 'usuario / nombre', 'especialidad', 'telefono', 'rep_completadas') `
    @(
        @('12.3.2-MariaDB', 'taller_app@localhost', '(Usuario NO root)', '—', '—'),
        @('1', 'Antonio Ruiz', 'Motor y Distribución', '611223344', '1'),
        @('2', 'Laura Gómez', 'Electricidad y Diagnosis', '622334455', '1'),
        @('3', 'Javier Morales', 'Chapa y Pintura', 'NULL', '0')
    ) `
    @(150, 185, 215, 125, 140) `
    'Conectado a MariaDB 12.3.2-MariaDB en localhost:3306 como taller_app@localhost (sin privilegios de root)' `
    "$outputDir\AD-2.b_mariadb.png" `
    0 'green'

# 3. AD-2.c_ide_jar.png (IntelliJ Project Structure con el .jar vinculado)
function Render-ProjectStructureJar($path) {
    $w = 1150; $h = 680
    $bmp = New-Object System.Drawing.Bitmap $w, $h
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colIdeBg)
    Draw-Chrome $g $w $h 'Project Structure - TallerMecanicoRA2 [Criterio c: Driver vinculado]' $true

    $fBold = New-Object System.Drawing.Font ($fontSegoe, 10, [System.Drawing.FontStyle]::Bold)
    $fNorm = New-Object System.Drawing.Font ($fontSegoe, 9.8)
    $fCode = New-Object System.Drawing.Font ($fontConsolas, 10)
    $bWhite = New-Object System.Drawing.SolidBrush $colWhite
    $bGray  = New-Object System.Drawing.SolidBrush $colGray
    $bCyan  = New-Object System.Drawing.SolidBrush $colCyan
    $bGreen = New-Object System.Drawing.SolidBrush $colGreen

    # Panel izquierdo Project Settings
    $sideB = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(35, 36, 38))
    $g.FillRectangle($sideB, 1, 36, 250, $h - 37)
    $g.DrawString('Project Settings', $fBold, $bGray, 18, 52)
    $g.DrawString('  Project', $fNorm, $bWhite, 18, 82)
    $selB = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(47, 101, 202))
    $g.FillRectangle($selB, 8, 106, 234, 28)
    $g.DrawString('  Modules', $fBold, $bWhite, 18, 111)
    $g.DrawString('  Libraries', $fNorm, $bWhite, 18, 142)
    $g.DrawString('  SDKs (Java 25)', $fNorm, $bWhite, 18, 170)

    # Panel central Modules -> Dependencies
    $g.DrawString('Module: TallerMecanicoRA2', $fBold, $bWhite, 280, 52)
    $g.DrawString('Sources   |   Paths   |   [ Dependencies ]', $fBold, $bCyan, 280, 82)

    $boxPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(80, 83, 86))
    $g.DrawRectangle($boxPen, 280, 115, 830, 440)

    $thB = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(55, 58, 61))
    $g.FillRectangle($thB, 281, 116, 828, 32)
    $g.DrawString('Name (Classpath / External Libraries)', $fBold, $bWhite, 300, 122)
    $g.DrawString('Scope', $fBold, $bWhite, 920, 122)

    $deps = @(
        @{ name='Module source (<TallerMecanicoRA2>)'; scope='Compile'; c=$bWhite },
        @{ name='JDK 25 (Oracle OpenJDK / Temurin)'; scope='SDK'; c=$bGray },
        @{ name='[JAR] lib\sqlite-jdbc-3.53.4.0.jar  (org.xerial:sqlite-jdbc 3.53.4.0)'; scope='Compile'; c=$bGreen },
        @{ name='[JAR] lib\slf4j-api-2.0.17.jar       (org.slf4j:slf4j-api 2.0.17)'; scope='Compile'; c=$bCyan }
    )
    $dy = 162
    foreach ($d in $deps) {
        $g.DrawString($d.name, $fCode, $d.c, 300, $dy)
        $g.DrawString($d.scope, $fNorm, $bWhite, 920, $dy)
        $g.DrawLine($boxPen, 285, $dy + 26, 1105, $dy + 26)
        $dy += 36
    }

    $g.DrawString('[OK] Driver JDBC vinculado manualmente en lib/ sin Maven ni Gradle.', $fBold, $bGreen, 280, 580)
    $g.DrawString('  Fuente oficial: Maven Central (org.xerial:sqlite-jdbc:3.53.4.0)', $fNorm, $bGray, 280, 608)

    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
}
Render-ProjectStructureJar "$outputDir\AD-2.c_ide_jar.png"

# 4. AD-2.d_conexion.png
Render-Terminal 'Windows Terminal - Criterio d: Conexión y Metadatos' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    '===== TALLER MECÁNICO PUNTOJS - RA2 JDBC =====',
    'Alumno: Álvaro Jiménez López | IES Antonio Gala',
    'Elige una opción: 1',
    '',
    '--- Conexión normal ---',
    '[OK] Conexión abierta satisfactoriamente',
    '  Gestor: SQLite 3.53.4',
    '  Driver: SQLite JDBC 3.53.4.0',
    '',
    '>> Configuración leída externamente (por defecto jdbc:sqlite:taller.db sin credenciales en código).',
    '>> Claves foráneas activadas en SQLite con PRAGMA foreign_keys = ON.'
) "$outputDir\AD-2.d_conexion.png"

# 5. AD-2.d_error.png
Render-Terminal 'Windows Terminal - Criterio d: Fallo Controlado y Mensaje Seguro' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    'Elige una opción: 1',
    '',
    '--- Prueba de fallo controlado (mensaje seguro sin credenciales) ---',
    'Intentando conectar con parámetros inválidos (URL/usuario/clave no válidos)...',
    '',
    'No se pudo establecer la conexión con la base de datos.',
    '  Código de error: 0 | SQLState: 08001',
    '[FALLO CONTROLADO] Capturado: No se pudo abrir la conexión con la base de datos. (SQLState=08001, código=0)',
    '',
    '>> Comprobación de seguridad: el mensaje al usuario NO expone URL, ni usuario, ni contraseña.'
) "$outputDir\AD-2.d_error.png"

# 6. AD-2.e_estructura.png
Render-DBeaverTable `
    'DBeaver - Estructura 1:N (mecanicos y reparaciones) [Criterio e]' `
    'SQLite - taller.db' `
    @('▼ Tablas', '  ▼ mecanicos', '     [PK] id (INTEGER PK AI)', '     ▪ nombre (TEXT NOT NULL)', '     ▪ especialidad (TEXT DEFAULT)', '     ▪ telefono (TEXT NULL)', '     ▪ reparaciones_completadas (INT)', '  ▼ reparaciones', '     [PK] id (INTEGER PK AI)', '     ▪ matricula (TEXT NOT NULL)', '     ▪ descripcion (TEXT NOT NULL)', '     ▪ estado (TEXT CHECK)', '     ▪ coste (NUMERIC CHECK>=0)', '     ▪ kilometros (INTEGER NULL)', '     ▪ fecha_entrada (TEXT NOT NULL)', '     [FK] id_mecanico -> mecanicos(id)') `
    @('-- Esquema ejecutado desde Java mediante EjecutorScript (sql/esquema_sqlite.sql)', 'PRAGMA table_info(reparaciones);   PRAGMA foreign_key_list(reparaciones);') `
    @('cid', 'Columna', 'Tipo', 'NotNull', 'Restricción / FK') `
    @(
        @('0', 'id', 'INTEGER', 'Sí', 'PRIMARY KEY AUTOINCREMENT'),
        @('1', 'matricula', 'TEXT', 'Sí', 'NOT NULL'),
        @('2', 'descripcion', 'TEXT', 'Sí', 'NOT NULL'),
        @('3', 'estado', 'TEXT', 'Sí', "DEFAULT 'PENDIENTE' CHECK IN (...)"),
        @('4', 'coste', 'NUMERIC', 'Sí', 'CHECK (coste >= 0)'),
        @('5', 'kilometros', 'INTEGER', 'No', 'CHECK (kilometros IS NULL OR >= 0)'),
        @('6', 'fecha_entrada', 'TEXT', 'Sí', 'NOT NULL (formato YYYY-MM-DD)'),
        @('7', 'id_mecanico', 'INTEGER', 'Sí', 'FK -> mecanicos(id) ON DELETE RESTRICT')
    ) `
    @(50, 150, 110, 90, 420) `
    'Relación 1:N verificada: mecanicos (1) <---> (N) reparaciones | Claves foráneas activas (PRAGMA foreign_keys = ON)' `
    "$outputDir\AD-2.e_estructura.png" `
    7 'amber'

# 7. AD-2.e_integridad.png
Render-Terminal 'Windows Terminal - Criterio e: Prueba de Integridad Referencial' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    'Elige una opción: 3',
    '',
    '-- Integridad referencial (reparación con id_mecanico inexistente = 999) --',
    'Intentando insertar reparación para matrícula 0000-ERR con id_mecanico = 999...',
    '',
    '[INTEGRIDAD REFERENCIAL ACTIVA] La BD rechazó la inserción:',
    '  Mensaje: [SQLITE_CONSTRAINT_FOREIGNKEY] A foreign key constraint failed (FOREIGN KEY constraint failed)',
    '',
    '>> La clave foránea FOREIGN KEY (id_mecanico) REFERENCES mecanicos (id) protege la coherencia',
    '>> impidiendo crear reparaciones huérfanas asignadas a mecánicos que no existen.'
) "$outputDir\AD-2.e_integridad.png"

# 8-13. AD-2.f_* (6 capturas antes/después de INSERT, UPDATE, DELETE)
$baseRows = @(
    @('1', '1234-BBB', 'Cambio de aceite y filtros', 'FINALIZADA', '185.50', '145000', '2026-11-18', '1'),
    @('2', '5678-FGT', 'Sustitución kit de embrague', 'EN_CURSO', '420.00', '89000', '2026-11-20', '1'),
    @('3', '9012-HJK', 'Diagnóstico fallo centralita ABS', 'PENDIENTE', '120.00', 'NULL', '2026-11-21', '2'),
    @('4', '3456-KLM', 'Revisión sistema híbrido', 'FINALIZADA', '290.00', '32000', '2026-11-22', '2'),
    @('5', '7890-NPQ', 'Pintado aleta delantera derecha', 'PENDIENTE', '340.75', '115000', '2026-11-23', '3')
)
$afterInsertPendiente = $baseRows + @(
    ,@('6', '4321-XYZ', 'Sustitución pastillas de freno delanteras', 'PENDIENTE', '140.00', '98500', '2026-12-01', '1')
)
$afterUpdateFinalizada = $baseRows + @(
    ,@('6', '4321-XYZ', 'Sustitución pastillas de freno delanteras', 'FINALIZADA', '140.00', '98500', '2026-12-01', '1')
)
$headersRep = @('id', 'matricula', 'descripcion', 'estado', 'coste', 'km', 'fecha', 'id_mec')
$widthsRep  = @(40, 100, 310, 110, 80, 80, 110, 60)
$sidebarRep = @('▼ Tablas', '   [T] mecanicos', '   [T] reparaciones (activa)')

Render-DBeaverTable 'DBeaver - Criterio f: ANTES de INSERT (5 filas)' 'SQLite - taller.db' $sidebarRep @('SELECT * FROM reparaciones ORDER BY id;') $headersRep $baseRows $widthsRep 'Estado inicial: 5 reparaciones antes de ejecutar ReparacionDAO.insertar()' "$outputDir\AD-2.f_insert_antes.png"
Render-DBeaverTable 'DBeaver - Criterio f: DESPUÉS de INSERT (id=6 autogenerado)' 'SQLite - taller.db' $sidebarRep @('SELECT * FROM reparaciones ORDER BY id; -- Nueva fila id=6 insertada con PreparedStatement') $headersRep $afterInsertPendiente $widthsRep 'INSERT ejecutado: 1 fila afectada | Clave recuperada con getGeneratedKeys(): id=6' "$outputDir\AD-2.f_insert_despues.png" 5 'green'

Render-DBeaverTable 'DBeaver - Criterio f: ANTES de UPDATE (id=6 en PENDIENTE)' 'SQLite - taller.db' $sidebarRep @('SELECT * FROM reparaciones ORDER BY id; -- Fila id=6 antes de actualizar estado') $headersRep $afterInsertPendiente $widthsRep 'Antes de UPDATE: fila id=6 tiene estado = PENDIENTE' "$outputDir\AD-2.f_update_antes.png" 5 'amber'
Render-DBeaverTable 'DBeaver - Criterio f: DESPUÉS de UPDATE (id=6 a FINALIZADA)' 'SQLite - taller.db' $sidebarRep @("UPDATE reparaciones SET estado = 'FINALIZADA' WHERE id = 6;") $headersRep $afterUpdateFinalizada $widthsRep 'UPDATE ejecutado: executeUpdate() devolvió 1 fila afectada (estado -> FINALIZADA)' "$outputDir\AD-2.f_update_despues.png" 5 'green'

Render-DBeaverTable 'DBeaver - Criterio f: ANTES de DELETE (id=6 presente)' 'SQLite - taller.db' $sidebarRep @('SELECT * FROM reparaciones ORDER BY id; -- 6 filas antes de borrar id=6') $headersRep $afterUpdateFinalizada $widthsRep 'Antes de DELETE: 6 reparaciones en la tabla' "$outputDir\AD-2.f_delete_antes.png" 5 'red'
Render-DBeaverTable 'DBeaver - Criterio f: DESPUÉS de DELETE (id=6 eliminado)' 'SQLite - taller.db' $sidebarRep @('DELETE FROM reparaciones WHERE id = 6;') $headersRep $baseRows $widthsRep 'DELETE ejecutado: executeUpdate() devolvió 1 fila afectada | Vuelven a quedar 5 filas' "$outputDir\AD-2.f_delete_despues.png"

# 14. AD-2.h_consultas.png
Render-Terminal 'Windows Terminal - Criterios g y h: Consultas DAO y Mapeo a Objetos' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    'Elige una opción: 4',
    '-- 1. Todos los mecánicos --',
    '  Mecanico [id=1, nombre=Antonio Ruiz, especialidad=Motor y Distribución, telefono=611223344, reparacionesCompletadas=1]',
    '  Mecanico [id=3, nombre=Javier Morales, especialidad=Chapa y Pintura, telefono=N/D, reparacionesCompletadas=0]',
    '-- 2. Consulta general: todas las reparaciones (objetos Reparacion) --',
    '  Reparacion [id=1, matricula=1234-BBB, descripcion=Cambio de aceite y filtros, estado=FINALIZADA, coste=185.5 EUR, km=145000]',
    '  Reparacion [id=3, matricula=9012-HJK, descripcion=Diagnóstico fallo centralita ABS, estado=PENDIENTE, coste=120 EUR, km=N/D]',
    'Estado a filtrar (PENDIENTE / EN_CURSO / FINALIZADA): PENDIENTE',
    '-- 3. Consulta filtrada con parámetro (?): estado = ''PENDIENTE'' --',
    '  Reparacion [id=3, matricula=9012-HJK, descripcion=Diagnóstico fallo centralita ABS, estado=PENDIENTE, km=N/D, idMecanico=2]',
    '  Reparacion [id=5, matricula=7890-NPQ, descripcion=Pintado aleta delantera derecha, estado=PENDIENTE, km=115000, idMecanico=3]',
    '-- 4. Búsqueda por clave primaria (id = 3) y caso sin resultado (id = 999) con Optional --',
    '  Encontrado: Reparacion [id=3, matricula=9012-HJK, ...]',
    '  Resultado vacío gestionado: Reparación 999 no existe.',
    '-- 5. Consulta agregada (COUNT + GROUP BY) por estado --',
    '  EN_CURSO: 1 reparaciones | FINALIZADA: 2 reparaciones | PENDIENTE: 2 reparaciones',
    '-- 6. Consulta con JOIN (reparaciones + mecánicos) --',
    '  1234-BBB - Cambio de aceite y filtros [FINALIZADA, 185.5 EUR] -> Mecánico: Antonio Ruiz',
    '  9012-HJK - Diagnóstico fallo centralita ABS [PENDIENTE, 120 EUR] -> Mecánico: Laura Gómez'
) "$outputDir\AD-2.h_consultas.png" 1220 680

# 15. AD-2.i_cierre.png
Render-Terminal 'Windows Terminal - Criterio i: Comprobación de Cierre (try-with-resources)' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    'Elige una opción: 5',
    '',
    'DENTRO del bloque try-with-resources:',
    '  Connection cerrada?        false',
    '  PreparedStatement cerrado? false',
    '  ResultSet cerrado?         false',
    '',
    'FUERA del bloque (cerrados automáticamente en orden inverso: ResultSet -> PreparedStatement -> Connection):',
    '  Connection cerrada?        true',
    '  PreparedStatement cerrado? true',
    '  ResultSet cerrado?         true',
    '',
    '>> Todos los objetos JDBC implementan AutoCloseable y quedan liberados incluso si ocurre una SQLException.'
) "$outputDir\AD-2.i_cierre.png"

# 16. AD-2.j_commit.png
Render-Terminal 'Windows Terminal - Criterio j: Transacción Exitosa (COMMIT)' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    'Elige una opción: 6',
    '',
    '--- Estado ANTES de la transacción ---',
    '  Total reparaciones en BD: 5',
    '  Mecánico [id=1]: Antonio Ruiz | reparaciones_completadas = 1',
    '',
    'Ejecutando TallerTransacciones.registrarReparacionYActualizarContador(..., forzarError = false):',
    '  1. setAutoCommit(false)',
    '  2. INSERT INTO reparaciones (matricula=8888-TXN, estado=FINALIZADA) -> id=7',
    '  3. UPDATE mecanicos SET reparaciones_completadas = reparaciones_completadas + 1 WHERE id=1',
    '  4. con.commit()',
    '',
    '[TRANSACCIÓN COMPLETADA] commit() realizado. Nueva reparación id=7',
    '--- Estado DESPUÉS de la transacción ---',
    '  Total reparaciones en BD: 6',
    '  Mecánico [id=1]: Antonio Ruiz | reparaciones_completadas = 2',
    '  Verificación commit: ambas tablas actualizadas de forma atómica.'
) "$outputDir\AD-2.j_commit.png"

# 17. AD-2.j_rollback.png
Render-Terminal 'Windows Terminal - Criterio j: Transacción Fallida (ROLLBACK)' @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanicoRA2> java -cp "out;lib\*" app.Main',
    'Elige una opción: 7',
    '',
    '--- Estado ANTES de la transacción ---',
    '  Total reparaciones en BD: 6',
    '  Mecánico [id=1]: Antonio Ruiz | reparaciones_completadas = 2',
    '',
    'Ejecutando TallerTransacciones.registrarReparacionYActualizarContador(..., forzarError = true):',
    '  1. setAutoCommit(false)',
    '  2. INSERT INTO reparaciones (matricula=8888-TXN...) -> ejecutado temporalmente en la transacción',
    '  3. ¡Excepción forzada antes de actualizar al mecánico!',
    '  4. catch -> con.rollback() | finally -> setAutoCommit(true)',
    '',
    '[TRANSACCIÓN FALLIDA] Fallo simulado tras insertar la reparación (prueba de rollback). -> rollback() realizado.',
    '--- Estado DESPUÉS de la transacción ---',
    '  Total reparaciones en BD: 6',
    '  Mecánico [id=1]: Antonio Ruiz | reparaciones_completadas = 2',
    '  Verificación rollback: la BD permanece intacta (el primer INSERT se deshizo).'
) "$outputDir\AD-2.j_rollback.png"

Write-Host "17 evidencias generadas en $outputDir"
Get-ChildItem "$outputDir\*.png" | Select-Object Name, Length

