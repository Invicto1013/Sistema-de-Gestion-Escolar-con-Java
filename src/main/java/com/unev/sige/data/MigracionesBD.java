package com.unev.sige.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Aplica al arrancar los scripts de esquema que vienen dentro del ejecutable ({@code /sql/migraciones.txt}).
 * Así el programa instalado en otro equipo crea por sí solo las tablas de las mejoras (planes, herramientas,
 * periodos, aula, etc.) sin pasar scripts a mano.
 *
 * <p>Los scripts de la lista son repetibles (CREATE TABLE IF NOT EXISTS, INSERT IGNORE o columnas
 * condicionadas). Cada uno se anota en {@code schema_migraciones} con su huella; si no cambió, no se repite.
 * No crea la base inicial: si falta la tabla {@code usuarios}, avisa y no toca nada.
 * Se desactiva con la variable {@code SIGE_AUTO_MIGRAR=false}.
 */
public final class MigracionesBD {

    private static final Logger LOG = Logger.getLogger(MigracionesBD.class.getName());
    static final String INDICE = "/sql/migraciones.txt";

    /** Resumen de una pasada. */
    public record Resultado(List<String> aplicadas, List<String> yaAplicadas, List<String> errores, boolean baseInicialPresente) {
        public boolean huboCambios() {
            return !aplicadas.isEmpty();
        }
    }

    private MigracionesBD() { }

    /** Nombres de los scripts, en orden, tal como están en el índice empaquetado. */
    public static List<String> scriptsEmpaquetados() {
        List<String> nombres = new ArrayList<>();
        try (InputStream in = MigracionesBD.class.getResourceAsStream(INDICE)) {
            if (in == null) {
                return nombres;
            }
            for (String linea : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                String n = linea.strip();
                if (!n.isEmpty() && !n.startsWith("#")) {
                    nombres.add(n);
                }
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo leer el índice de migraciones", e);
        }
        return nombres;
    }

    public static String leerScript(String nombre) throws IOException {
        try (InputStream in = MigracionesBD.class.getResourceAsStream("/sql/" + nombre)) {
            if (in == null) {
                throw new IOException("Falta el script empaquetado: " + nombre);
            }
            String texto = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return texto.startsWith("﻿") ? texto.substring(1) : texto;
        }
    }

    public static String huella(String texto) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean habilitadas() {
        String v = ConexionBD.configuracion("SIGE_AUTO_MIGRAR", "auto.migrar");
        return v == null || !"false".equalsIgnoreCase(v.strip());
    }

    /** Aplica en segundo plano (hilo daemon) y registra el resultado en el log. */
    public static Thread aplicarEnSegundoPlano() {
        Thread t = new Thread(() -> {
            try (Connection c = ConexionBD.obtener()) {
                Resultado r = aplicarPendientes(c);
                LOG.info("Migraciones: aplicadas=" + r.aplicadas() + " omitidas=" + r.yaAplicadas().size()
                        + " errores=" + r.errores());
            } catch (SQLException | RuntimeException e) {
                LOG.log(Level.WARNING, "No se pudieron revisar las migraciones: " + e.getMessage());
            }
        }, "SIGE-Migraciones");
        t.setDaemon(true);
        t.start();
        return t;
    }

    public static Resultado aplicarPendientes(Connection c) throws SQLException {
        List<String> aplicadas = new ArrayList<>();
        List<String> ya = new ArrayList<>();
        List<String> errores = new ArrayList<>();
        if (!existeTabla(c, "usuarios")) {
            LOG.warning("La base no tiene la estructura inicial (tabla usuarios). Ejecuta sql/sige_completo.sql una vez.");
            return new Resultado(aplicadas, ya, errores, false);
        }
        try (Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS schema_migraciones ("
                    + "nombre VARCHAR(120) NOT NULL PRIMARY KEY, huella CHAR(64) NOT NULL, "
                    + "aplicada_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
        for (String nombre : scriptsEmpaquetados()) {
            try {
                String texto = leerScript(nombre);
                String h = huella(texto);
                if (h.equals(huellaGuardada(c, nombre))) {
                    ya.add(nombre);
                    continue;
                }
                try (Statement st = c.createStatement()) {
                    for (String sentencia : ScriptSql.dividir(texto)) {
                        st.execute(sentencia);
                    }
                }
                guardar(c, nombre, h);
                aplicadas.add(nombre);
            } catch (IOException | SQLException e) {
                errores.add(nombre + ": " + e.getMessage());
                LOG.log(Level.WARNING, "Migración con error: " + nombre, e);
            }
        }
        return new Resultado(aplicadas, ya, errores, true);
    }

    private static boolean existeTabla(Connection c, String tabla) throws SQLException {
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getTables(c.getCatalog(), null, tabla, new String[] {"TABLE"})) {
            return rs.next();
        }
    }

    private static String huellaGuardada(Connection c, String nombre) throws SQLException {
        try (var ps = c.prepareStatement("SELECT huella FROM schema_migraciones WHERE nombre = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private static void guardar(Connection c, String nombre, String huella) throws SQLException {
        try (var ps = c.prepareStatement("REPLACE INTO schema_migraciones (nombre, huella) VALUES (?, ?)")) {
            ps.setString(1, nombre);
            ps.setString(2, huella);
            ps.executeUpdate();
        }
    }
}
