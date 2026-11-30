package com.unev.sige.data;

import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;

/** Foto rápida del estado del equipo y de la conexión, para el log de arranque y para soporte. */
public final class Diagnostico {

    private static final Logger LOG = Logger.getLogger(Diagnostico.class.getName());

    private Diagnostico() { }

    public static String formatoBytes(long bytes) {
        if (bytes < 0) {
            return "desconocido";
        }
        if (bytes < 1024) {
            return bytes + " B";
        }
        double v = bytes;
        String[] u = {"KB", "MB", "GB", "TB"};
        int i = -1;
        while (v >= 1024 && i < u.length - 1) {
            v /= 1024;
            i++;
        }
        return String.format(java.util.Locale.ROOT, "%.1f %s", v, u[i]);
    }

    /** Texto con varias líneas; no lanza excepciones aunque la base no responda. */
    public static String resumen() {
        StringBuilder sb = new StringBuilder("Diagnóstico de SIGE\n");
        sb.append("  Java: ").append(System.getProperty("java.version")).append(" (").append(System.getProperty("os.name")).append(")\n");
        Runtime rt = Runtime.getRuntime();
        sb.append("  Memoria máxima: ").append(formatoBytes(rt.maxMemory())).append(", procesadores: ").append(rt.availableProcessors()).append('\n');
        File carpeta = Path.of("").toAbsolutePath().toFile();
        sb.append("  Espacio libre en ").append(carpeta).append(": ").append(formatoBytes(carpeta.getUsableSpace())).append('\n');
        if (!ConexionBD.estaConfigurada()) {
            sb.append("  Base de datos: sin configurar\n");
        } else {
            long ini = System.nanoTime();
            try (Connection c = ConexionBD.obtener()) {
                boolean ok = c.isValid(3);
                sb.append("  Base de datos: ").append(ok ? "responde" : "no valida").append(" en ")
                        .append((System.nanoTime() - ini) / 1_000_000).append(" ms\n");
            } catch (SQLException | RuntimeException e) {
                sb.append("  Base de datos: sin respuesta (").append(e.getMessage()).append(")\n");
            }
            sb.append("  Pool: ").append(ConexionBD.estadoPool()).append('\n');
        }
        sb.append("  Migraciones empaquetadas: ").append(MigracionesBD.scriptsEmpaquetados().size());
        return sb.toString();
    }

    public static Thread registrarEnSegundoPlano() {
        Thread t = new Thread(() -> LOG.info(resumen()), "SIGE-Diagnostico");
        t.setDaemon(true);
        t.start();
        return t;
    }
}
