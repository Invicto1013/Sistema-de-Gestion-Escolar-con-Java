package com.unev.sige.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Modo sin internet: el ejecutable usa una base H2 (modo MySQL) guardada en este equipo, en lugar de la nube.
 * Se activa con {@code db.mode=local} en config.properties o con la variable {@code SIGE_MODO=local}.
 * La primera vez crea las tablas con {@code /sql/sige_completo.sql}. Fase 1: no sincroniza con la nube.
 */
public final class ModoLocal {

    private static final Logger LOG = Logger.getLogger(ModoLocal.class.getName());
    public static final String CLAVE_MODO = "db.mode";
    public static final String VALOR_LOCAL = "local";
    static final String SCRIPT = "sige_completo.sql";
    private static final String OPCIONES = ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE"
            + ";DB_CLOSE_ON_EXIT=FALSE;NON_KEYWORDS=KEY,VALUE,YEAR,USER,MONTH,DAY,HOUR,MINUTE,SECOND";

    private ModoLocal() { }

    public static boolean esLocal(String valor) {
        return valor != null && VALOR_LOCAL.equalsIgnoreCase(valor.strip());
    }

    /** Carpeta donde vive la base local de este usuario. */
    public static Path carpeta() {
        return ConfiguracionUsuario.carpeta().resolve("local");
    }

    /** Dirección JDBC de la base local (la propiedad {@code sige.local.url} la reemplaza, para pruebas). */
    public static String url() {
        String forzada = System.getProperty("sige.local.url");
        if (forzada != null && !forzada.isBlank()) {
            return forzada.trim();
        }
        return "jdbc:h2:file:" + carpeta().resolve("sige").toAbsolutePath().toString().replace('\\', '/') + OPCIONES;
    }

    /** Crea la carpeta de datos si hace falta. */
    public static void prepararCarpeta() throws IOException {
        Files.createDirectories(carpeta());
    }

    /** Crea las tablas si la base está vacía. Devuelve los errores de sentencias (vacío = todo bien). */
    public static List<String> inicializar(Connection c) throws SQLException {
        List<String> errores = new ArrayList<>();
        if (existeTabla(c, "usuarios")) {
            return errores;
        }
        String script;
        try {
            script = MigracionesBD.leerScript(SCRIPT);
        } catch (IOException e) {
            throw new SQLException("Falta el script de la base local: " + e.getMessage(), e);
        }
        // El volcado de MySQL va en orden alfabético y sus claves foráneas apuntan hacia delante (MySQL las
        // desactivaba al importar). Aquí se reintentan las que fallan hasta que no haya más progreso.
        List<String> pendientes = new ArrayList<>(AdaptadorSqlLocal.adaptarScript(script));
        List<String> ultimoError = new ArrayList<>();
        try (Statement st = c.createStatement()) {
            boolean avance = true;
            while (!pendientes.isEmpty() && avance) {
                avance = false;
                List<String> fallidas = new ArrayList<>();
                ultimoError.clear();
                for (String sentencia : pendientes) {
                    try {
                        st.execute(sentencia);
                        avance = true;
                    } catch (SQLException e) {
                        fallidas.add(sentencia);
                        String resumen = sentencia.length() > 80 ? sentencia.substring(0, 80) + "…" : sentencia;
                        ultimoError.add(resumen.replaceAll("\\s+", " ") + " -> " + e.getMessage().replaceAll("\\s+", " "));
                    }
                }
                pendientes = fallidas;
            }
        }
        errores.addAll(ultimoError);
        if (!errores.isEmpty()) {
            LOG.log(Level.WARNING, "Base local: {0} sentencias con error", errores.size());
        }
        return errores;
    }

    private static boolean existeTabla(Connection c, String tabla) throws SQLException {
        DatabaseMetaData md = c.getMetaData();
        for (String nombre : new String[] {tabla, tabla.toUpperCase()}) {
            try (ResultSet rs = md.getTables(null, null, nombre, new String[] {"TABLE"})) {
                if (rs.next()) {
                    return true;
                }
            }
        }
        return false;
    }
}
