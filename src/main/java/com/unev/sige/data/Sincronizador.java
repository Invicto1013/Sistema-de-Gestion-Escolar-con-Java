package com.unev.sige.data;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Sincronización entre la base local (H2, modo sin internet) y la nube (MySQL/TiDB). Fase 2.
 *
 * <p><b>Descargar</b> copia los datos de la nube a la local (la nube manda) y guarda una «base» con la huella de
 * las filas sincronizables. <b>Subir</b> compara cada fila local contra esa base y contra la nube: lo nuevo o
 * cambiado solo en la local se envía; si ambos lados cambiaron la misma fila, es un <i>conflicto</i> y NO se toca.
 * Se sincronizan <b>asistencias</b> y <b>notas</b> (con el estado de la materia y el promedio del estudiante, igual que
 * el guardado normal). Lo demás se mantiene al día solo bajando datos. No se propagan borrados.
 */
public final class Sincronizador {

    /** Tablas que no se bajan: sesiones, bitácoras, auditoría, pagos y control interno. */
    static final Set<String> EXCLUIDAS = Set.of("sesiones_web", "controlador_sesiones", "bitacora_accesos", "auditoria",
            "schema_migraciones", "pagos_suscripcion", "sync_base", "sync_meta");

    public record ResultadoDescarga(int tablas, long filas, List<String> omitidas) { }

    public record ResultadoSubida(int asistenciasNuevas, int asistenciasActualizadas, int notasNuevas, int notasActualizadas,
                                  List<String> conflictos, List<String> omitidos) {
        public int enviados() {
            return asistenciasNuevas + asistenciasActualizadas + notasNuevas + notasActualizadas;
        }
    }

    /** Definición de una tabla sincronizable: claves naturales, columnas de valor y cómo leerla. */
    record TablaSync(String tabla, List<String> claves, List<String> valores, String sqlLectura) {
        List<String> todas() {
            List<String> t = new ArrayList<>(claves);
            t.addAll(valores);
            return t;
        }
    }

    static final TablaSync ASISTENCIAS = new TablaSync("asistencias", List.of("id_detalle_inscripcion", "fecha"),
            List.of("presente", "observacion"),
            "SELECT id_detalle_inscripcion, fecha, presente, observacion FROM asistencias");

    static final TablaSync NOTAS = new TablaSync("calificaciones", List.of("id_detalle_inscripcion"),
            List.of("nota_parcial1", "nota_parcial2", "nota_examen_final", "nota_final", "calificacion_literal", "estado_materia"),
            "SELECT c.id_detalle_inscripcion, c.nota_parcial1, c.nota_parcial2, c.nota_examen_final, c.nota_final, "
                    + "c.calificacion_literal, d.estado_materia FROM calificaciones c "
                    + "JOIN detalle_inscripciones d ON d.id_detalle_inscripcion = c.id_detalle_inscripcion");

    private static final List<TablaSync> SINCRONIZABLES = List.of(ASISTENCIAS, NOTAS);
    private static final String NULO = "∅";

    private Sincronizador() { }

    // ---------------------------------------------------------------- conexión a la nube

    public static boolean nubeConfigurada() {
        String url = ConexionBD.configuracion("SIGE_DB_URL", "db.url");
        String usuario = ConexionBD.configuracion("SIGE_DB_USER", "db.user");
        return url != null && !url.isBlank() && usuario != null && !usuario.isBlank();
    }

    /** Abre una conexión a la nube con los datos de db.url/db.user/db.password (sin pool; quien llama la cierra). */
    public static Connection abrirNube() throws SQLException {
        if (!nubeConfigurada()) {
            throw new SQLException("Faltan los datos de la nube (dirección y usuario de la base de datos).");
        }
        String clave = ConexionBD.configuracion("SIGE_DB_PASSWORD", "db.password");
        return DriverManager.getConnection(UrlJdbc.conTiempos(ConexionBD.configuracion("SIGE_DB_URL", "db.url")),
                ConexionBD.configuracion("SIGE_DB_USER", "db.user"), clave == null ? "" : clave);
    }

    // ---------------------------------------------------------------- descargar

    /** Cuántas filas locales difieren de lo último descargado (nuevas o cambiadas): lo que aún no se ha subido. */
    public static int pendientes(Connection local) throws SQLException {
        crearControl(local);
        int n = 0;
        for (TablaSync t : SINCRONIZABLES) {
            Map<String, String> base = leerBase(local, t.tabla());
            for (Map.Entry<String, Fila> e : leer(local, t).entrySet()) {
                if (!e.getValue().huella.equals(base.get(e.getKey()))) {
                    n++;
                }
            }
        }
        return n;
    }

    /** true si la base local ya se sincronizó alguna vez con la nube. */
    public static boolean tieneBase(Connection local) throws SQLException {
        crearControl(local);
        try (Statement st = local.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM sync_base")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * Reemplaza los datos locales por los de la nube. Si hay cambios sin subir y no se fuerza, lanza
     * IllegalStateException para no perderlos.
     */
    public static ResultadoDescarga descargar(Connection nube, Connection local, boolean forzar) throws SQLException {
        crearControl(local);
        if (!forzar && tieneBase(local)) {
            int p = pendientes(local);
            if (p > 0) {
                throw new IllegalStateException("Hay " + p + " cambio(s) locales sin enviar a la nube. Envíalos primero.");
            }
        }
        Set<String> enNube = tablas(nube, nube.getCatalog(), null);
        Set<String> enLocal = tablas(local, null, local.getSchema());
        List<String> omitidas = new ArrayList<>();
        int tablas = 0;
        long filas = 0;
        boolean auto = local.getAutoCommit();
        local.setAutoCommit(false);
        try (Statement st = local.createStatement()) {
            st.execute("SET REFERENTIAL_INTEGRITY FALSE");
            try {
                for (String t : enLocal) {
                    if (EXCLUIDAS.contains(t)) {
                        continue;
                    }
                    if (!enNube.contains(t)) {
                        omitidas.add(t + " (no existe en la nube)");
                        continue;
                    }
                    filas += copiarTabla(nube, local, t);
                    tablas++;
                }
            } finally {
                st.execute("SET REFERENTIAL_INTEGRITY TRUE");
            }
            guardarBase(local);
            try (PreparedStatement ps = local.prepareStatement("MERGE INTO sync_meta (clave, valor) KEY (clave) VALUES ('ultima_descarga', ?)")) {
                ps.setString(1, java.time.LocalDateTime.now().toString());
                ps.executeUpdate();
            }
            local.commit();
        } catch (SQLException | RuntimeException e) {
            local.rollback();
            throw e;
        } finally {
            local.setAutoCommit(auto);
        }
        return new ResultadoDescarga(tablas, filas, omitidas);
    }

    private static long copiarTabla(Connection nube, Connection local, String tabla) throws SQLException {
        List<String> colsLocal = columnas(local, null, local.getSchema(), tabla);
        Set<String> colsNube = new LinkedHashSet<>(columnas(nube, nube.getCatalog(), null, tabla));
        List<String> cols = new ArrayList<>();
        for (String c : colsLocal) {
            if (colsNube.contains(c)) {
                cols.add(c);
            }
        }
        try (Statement st = local.createStatement()) {
            st.executeUpdate("DELETE FROM " + tabla);
        }
        if (cols.isEmpty()) {
            return 0;
        }
        String lista = String.join(", ", cols);
        String marcas = String.join(", ", java.util.Collections.nCopies(cols.size(), "?"));
        long n = 0;
        try (Statement lee = nube.createStatement(); ResultSet rs = lee.executeQuery("SELECT " + lista + " FROM " + tabla);
             PreparedStatement ins = local.prepareStatement("INSERT INTO " + tabla + " (" + lista + ") VALUES (" + marcas + ")")) {
            int lote = 0;
            while (rs.next()) {
                for (int i = 1; i <= cols.size(); i++) {
                    ins.setObject(i, rs.getObject(i));
                }
                ins.addBatch();
                n++;
                if (++lote >= 500) {
                    ins.executeBatch();
                    lote = 0;
                }
            }
            if (lote > 0) {
                ins.executeBatch();
            }
        }
        reiniciarContador(local, tabla);
        return n;
    }

    /** H2 no avanza el contador al insertar ids explícitos: se deja en MAX+1 para que lo local siga sin chocar. */
    private static void reiniciarContador(Connection local, String tabla) {
        try {
            List<String> pk = new ArrayList<>();
            try (ResultSet rs = local.getMetaData().getPrimaryKeys(null, local.getSchema(), tabla.toUpperCase(Locale.ROOT))) {
                while (rs.next()) {
                    pk.add(rs.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
                }
            }
            if (pk.size() != 1) {
                return;
            }
            long siguiente = 1;
            try (Statement st = local.createStatement(); ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(" + pk.get(0) + "), 0) + 1 FROM " + tabla)) {
                if (rs.next()) {
                    siguiente = rs.getLong(1);
                }
            }
            try (Statement st = local.createStatement()) {
                st.execute("ALTER TABLE " + tabla + " ALTER COLUMN " + pk.get(0) + " RESTART WITH " + siguiente);
            }
        } catch (SQLException e) {
            // la clave no es autonumérica: no hay contador que reiniciar
        }
    }

    // ---------------------------------------------------------------- subir

    public static ResultadoSubida subir(Connection nube, Connection local) throws SQLException {
        crearControl(local);
        List<String> conflictos = new ArrayList<>();
        List<String> omitidos = new ArrayList<>();
        int[] c = new int[4];
        boolean auto = nube.getAutoCommit();
        nube.setAutoCommit(false);
        try {
            subirTabla(nube, local, ASISTENCIAS, conflictos, omitidos, c, 0);
            subirTabla(nube, local, NOTAS, conflictos, omitidos, c, 2);
            nube.commit();
        } catch (SQLException | RuntimeException e) {
            nube.rollback();
            throw e;
        } finally {
            nube.setAutoCommit(auto);
        }
        return new ResultadoSubida(c[0], c[1], c[2], c[3], conflictos, omitidos);
    }

    private static void subirTabla(Connection nube, Connection local, TablaSync t, List<String> conflictos, List<String> omitidos,
                                   int[] cont, int desplazamiento) throws SQLException {
        Map<String, String> base = leerBase(local, t.tabla());
        Map<String, Fila> loc = leer(local, t);
        Map<String, Fila> cl = leer(nube, t);
        boolean notas = t == NOTAS;
        Set<Integer> estudiantes = new LinkedHashSet<>();
        for (Map.Entry<String, Fila> e : loc.entrySet()) {
            String clave = e.getKey();
            Fila f = e.getValue();
            String bh = base.get(clave);
            if (f.huella.equals(bh)) {
                continue; // sin cambios desde la última descarga
            }
            Fila n = cl.get(clave);
            String que = t.tabla() + " " + clave;
            boolean nueva;
            if (bh == null) {
                if (n != null && n.huella.equals(f.huella)) {
                    marcar(local, t.tabla(), clave, f.huella);
                    continue;
                }
                if (n != null) {
                    conflictos.add(que + ": ya existe en la nube con otros valores.");
                    continue;
                }
                nueva = true;
            } else {
                if (n == null) {
                    conflictos.add(que + ": fue borrada en la nube.");
                    continue;
                }
                if (n.huella.equals(f.huella)) {
                    marcar(local, t.tabla(), clave, f.huella);
                    continue;
                }
                if (!n.huella.equals(bh)) {
                    conflictos.add(que + ": cambió en la nube y en este equipo.");
                    continue;
                }
                nueva = false;
            }
            try {
                if (notas) {
                    String motivo = bloqueoNota(nube, ((Number) f.valores[0]).intValue());
                    if (motivo != null) {
                        omitidos.add(que + ": " + motivo);
                        continue;
                    }
                    escribirNota(nube, f, nueva, estudiantes);
                } else {
                    escribirAsistencia(nube, f, nueva);
                }
            } catch (SQLException ex) {
                omitidos.add(que + ": " + String.valueOf(ex.getMessage()).replaceAll("\\s+", " "));
                continue;
            }
            cont[desplazamiento + (nueva ? 0 : 1)]++;
            marcar(local, t.tabla(), clave, f.huella);
            if (notas) {
                AuditoriaDAO.registrar(nube, null, "NOTA_SINCRONIZADA", "calificacion", String.valueOf(f.valores[0]),
                        "Nota enviada desde un equipo sin conexión (" + (nueva ? "nueva" : "actualizada") + ").", null, "OK");
            }
        }
        for (int est : estudiantes) {
            recalcularPromedio(nube, est);
        }
        if (cont[desplazamiento] + cont[desplazamiento + 1] > 0 && !notas) {
            AuditoriaDAO.registrar(nube, null, "ASISTENCIA_SINCRONIZADA", "asistencia", "lote",
                    cont[desplazamiento] + " nueva(s) y " + cont[desplazamiento + 1] + " actualizada(s) desde un equipo sin conexión.", null, "OK");
        }
    }

    private static void escribirAsistencia(Connection nube, Fila f, boolean nueva) throws SQLException {
        Object[] v = f.valores; // id_detalle_inscripcion, fecha, presente, observacion
        if (!nueva) {
            try (PreparedStatement ps = nube.prepareStatement("UPDATE asistencias SET presente = ?, observacion = ? "
                    + "WHERE id_detalle_inscripcion = ? AND fecha = ?")) {
                ps.setObject(1, v[2]);
                ps.setObject(2, v[3]);
                ps.setObject(3, v[0]);
                ps.setObject(4, v[1]);
                ps.executeUpdate();
            }
            return;
        }
        try (PreparedStatement ps = nube.prepareStatement("INSERT INTO asistencias (id_detalle_inscripcion, fecha, presente, observacion) VALUES (?, ?, ?, ?)")) {
            for (int i = 0; i < 4; i++) {
                ps.setObject(i + 1, v[i]);
            }
            ps.executeUpdate();
        }
    }

    /** Devuelve el motivo si la nota no debe enviarse (período cerrado en la nube); null si se puede. */
    private static String bloqueoNota(Connection nube, int idDetalle) throws SQLException {
        String sql = "SELECT p.estado FROM detalle_inscripciones d JOIN inscripciones i ON i.id_inscripcion = d.id_inscripcion "
                + "LEFT JOIN periodos_lectivos p ON p.nombre = i.periodo_lectivo WHERE d.id_detalle_inscripcion = ?";
        try (PreparedStatement ps = nube.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "la inscripción ya no existe en la nube";
                }
                return "CERRADO".equals(rs.getString(1)) ? "el período está cerrado en la nube (solo corrección del administrador)" : null;
            }
        }
    }

    private static void escribirNota(Connection nube, Fila f, boolean nueva, Set<Integer> estudiantes) throws SQLException {
        Object[] v = f.valores; // id_detalle, p1, p2, examen, final, literal, estado_materia
        int filas;
        try (PreparedStatement ps = nube.prepareStatement("UPDATE calificaciones SET nota_parcial1 = ?, nota_parcial2 = ?, "
                + "nota_examen_final = ?, nota_final = ?, calificacion_literal = ? WHERE id_detalle_inscripcion = ?")) {
            for (int i = 1; i <= 5; i++) {
                ps.setObject(i, v[i]);
            }
            ps.setObject(6, v[0]);
            filas = ps.executeUpdate();
        }
        if (filas == 0) {
            try (PreparedStatement ps = nube.prepareStatement("INSERT INTO calificaciones (nota_parcial1, nota_parcial2, "
                    + "nota_examen_final, nota_final, calificacion_literal, id_detalle_inscripcion) VALUES (?, ?, ?, ?, ?, ?)")) {
                for (int i = 1; i <= 5; i++) {
                    ps.setObject(i, v[i]);
                }
                ps.setObject(6, v[0]);
                ps.executeUpdate();
            }
        }
        try (PreparedStatement ps = nube.prepareStatement("UPDATE detalle_inscripciones SET estado_materia = ? WHERE id_detalle_inscripcion = ?")) {
            ps.setObject(1, v[6]);
            ps.setObject(2, v[0]);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = nube.prepareStatement("SELECT i.id_estudiante FROM detalle_inscripciones d "
                + "JOIN inscripciones i ON i.id_inscripcion = d.id_inscripcion WHERE d.id_detalle_inscripcion = ?")) {
            ps.setObject(1, v[0]);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    estudiantes.add(rs.getInt(1));
                }
            }
        }
    }

    /** Mismo cálculo que el guardado normal de notas: promedio de las materias ya evaluadas. */
    private static void recalcularPromedio(Connection nube, int idEstudiante) throws SQLException {
        String sql = "UPDATE estudiantes SET promedio_academico = (SELECT COALESCE(AVG(c.nota_final), 0) FROM calificaciones c "
                + "JOIN detalle_inscripciones d ON d.id_detalle_inscripcion = c.id_detalle_inscripcion "
                + "JOIN inscripciones i ON i.id_inscripcion = d.id_inscripcion "
                + "WHERE i.id_estudiante = ? AND d.estado_materia IN ('Aprobada', 'Reprobada')) WHERE id_estudiante = ?";
        try (PreparedStatement ps = nube.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idEstudiante);
            ps.executeUpdate();
        }
    }

    // ---------------------------------------------------------------- base de huellas y lectura

    private record Fila(String huella, Object[] valores) { }

    private static void crearControl(Connection local) throws SQLException {
        try (Statement st = local.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS sync_base (tabla VARCHAR(40) NOT NULL, clave VARCHAR(200) NOT NULL, "
                    + "huella CHAR(64) NOT NULL, PRIMARY KEY (tabla, clave))");
            st.execute("CREATE TABLE IF NOT EXISTS sync_meta (clave VARCHAR(40) NOT NULL PRIMARY KEY, valor VARCHAR(200) NOT NULL)");
        }
    }

    /** Fecha y hora (texto) de la última descarga, o null si nunca se descargó. */
    public static String ultimaDescarga(Connection local) throws SQLException {
        crearControl(local);
        try (Statement st = local.createStatement(); ResultSet rs = st.executeQuery("SELECT valor FROM sync_meta WHERE clave = 'ultima_descarga'")) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    private static Map<String, String> leerBase(Connection local, String tabla) throws SQLException {
        Map<String, String> m = new LinkedHashMap<>();
        try (PreparedStatement ps = local.prepareStatement("SELECT clave, huella FROM sync_base WHERE tabla = ?")) {
            ps.setString(1, tabla);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.put(rs.getString(1), rs.getString(2));
                }
            }
        }
        return m;
    }

    private static void guardarBase(Connection local) throws SQLException {
        try (Statement st = local.createStatement()) {
            st.executeUpdate("DELETE FROM sync_base");
        }
        try (PreparedStatement ps = local.prepareStatement("INSERT INTO sync_base (tabla, clave, huella) VALUES (?, ?, ?)")) {
            for (TablaSync t : SINCRONIZABLES) {
                for (Map.Entry<String, Fila> e : leer(local, t).entrySet()) {
                    ps.setString(1, t.tabla());
                    ps.setString(2, e.getKey());
                    ps.setString(3, e.getValue().huella);
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
    }

    private static void marcar(Connection local, String tabla, String clave, String huella) throws SQLException {
        try (PreparedStatement ps = local.prepareStatement("MERGE INTO sync_base (tabla, clave, huella) KEY (tabla, clave) VALUES (?, ?, ?)")) {
            ps.setString(1, tabla);
            ps.setString(2, clave);
            ps.setString(3, huella);
            ps.executeUpdate();
        }
    }

    /** Filas de la tabla indexadas por clave natural, con su huella (valores normalizados para comparar H2 con MySQL). */
    private static Map<String, Fila> leer(Connection c, TablaSync t) throws SQLException {
        Map<String, Fila> m = new LinkedHashMap<>();
        int nClaves = t.claves().size();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(t.sqlLectura())) {
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            while (rs.next()) {
                StringBuilder clave = new StringBuilder();
                StringBuilder valor = new StringBuilder();
                Object[] crudos = new Object[n];
                for (int i = 1; i <= n; i++) {
                    crudos[i - 1] = rs.getObject(i);
                    String norm = normalizar(rs.getString(i), md.getColumnType(i));
                    StringBuilder destino = i <= nClaves ? clave : valor;
                    if (destino.length() > 0) {
                        destino.append(i <= nClaves ? "|" : "\u0001");
                    }
                    destino.append(norm);
                }
                m.put(clave.toString(), new Fila(sha256(valor.toString()), crudos));
            }
        }
        return m;
    }

    static String normalizar(String s, int tipoSql) {
        if (s == null) {
            return NULO;
        }
        switch (tipoSql) {
            case Types.TINYINT, Types.SMALLINT, Types.INTEGER, Types.BIGINT, Types.DOUBLE, Types.FLOAT, Types.REAL,
                    Types.DECIMAL, Types.NUMERIC, Types.BIT, Types.BOOLEAN -> {
                if ("true".equalsIgnoreCase(s)) {
                    return "1";
                }
                if ("false".equalsIgnoreCase(s)) {
                    return "0";
                }
                try {
                    return new BigDecimal(s.trim()).stripTrailingZeros().toPlainString();
                } catch (NumberFormatException e) {
                    return s;
                }
            }
            default -> {
                return s;
            }
        }
    }

    private static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------------------------------------------------------------- metadatos

    private static Set<String> tablas(Connection c, String catalogo, String esquema) throws SQLException {
        Set<String> r = new LinkedHashSet<>();
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getTables(catalogo, esquema, "%", new String[] {"TABLE"})) {
            while (rs.next()) {
                r.add(rs.getString("TABLE_NAME").toLowerCase(Locale.ROOT));
            }
        }
        return r;
    }

    private static List<String> columnas(Connection c, String catalogo, String esquema, String tabla) throws SQLException {
        List<String> r = new ArrayList<>();
        DatabaseMetaData md = c.getMetaData();
        for (String nombre : new String[] {tabla, tabla.toUpperCase(Locale.ROOT)}) {
            try (ResultSet rs = md.getColumns(catalogo, esquema, nombre, "%")) {
                while (rs.next()) {
                    r.add(rs.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
                }
            }
            if (!r.isEmpty()) {
                break;
            }
        }
        return r;
    }
}
