package com.unev.sige.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Traduce las sentencias de {@code sige_completo.sql} (MySQL 8) a lo que entiende la base local H2 en modo MySQL:
 * quita opciones propias del motor (ENGINE, CHARSET, COLLATE, UNSIGNED) y las sentencias de sesión (SET, USE, LOCK).
 * No toca los datos. Es una clase pura: se prueba sin base de datos.
 */
public final class AdaptadorSqlLocal {

    private static final Pattern SESION = Pattern.compile("(?is)^\\s*(SET|USE|LOCK|UNLOCK|DELIMITER)\\b.*");
    private static final Pattern LLAVES = Pattern.compile("(?is)^\\s*ALTER\\s+TABLE\\s+\\S+\\s+(DISABLE|ENABLE)\\s+KEYS\\s*$");
    private static final Pattern MOTOR = Pattern.compile("(?is)\\)\\s*ENGINE\\s*=.*$");
    private static final Pattern JUEGO = Pattern.compile("(?i)\\s+(CHARACTER\\s+SET|CHARSET)\\s*=?\\s*\\w+");
    private static final Pattern COLACION = Pattern.compile("(?i)\\s+COLLATE\\s*=?\\s*\\w+");
    private static final Pattern SIN_SIGNO = Pattern.compile("(?i)\\s+UNSIGNED\\b");
    private static final Pattern COMENTARIO_COLUMNA = Pattern.compile("(?i)\\s+COMMENT\\s+'[^']*'");

    /** Patrón de los scripts: SET @ddl = IF(@existe=0, 'ALTER TABLE ...', 'SELECT 1'). En una base nueva siempre aplica. */
    private static final Pattern DDL_CONDICIONAL = Pattern.compile(
            "(?is)^\\s*SET\\s+@\\w+\\s*=\\s*IF\\(.*?,\\s*'(ALTER\\s+TABLE[^']*)'\\s*,\\s*'SELECT 1'\\s*\\)\\s*$");
    private static final Pattern PREPARADAS = Pattern.compile("(?is)^\\s*(PREPARE|EXECUTE|DEALLOCATE)\\b.*");

    private static final Pattern TABLA = Pattern.compile("(?is)^\\s*CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?`?(\\w+)`?");
    private static final Pattern INDICE = Pattern.compile(
            "(?i)(?<!FOREIGN )(?<!PRIMARY )\\b((?:UNIQUE\\s+)?(?:KEY|INDEX))\\s+`?(\\w+)`?\\s*\\(");

    private AdaptadorSqlLocal() { }

    /** Sentencia lista para H2, o vacío si debe omitirse. */
    public static Optional<String> adaptar(String sentencia) {
        if (sentencia == null || sentencia.isBlank()) {
            return Optional.empty();
        }
        var condicional = DDL_CONDICIONAL.matcher(sentencia);
        if (condicional.matches()) {
            return Optional.of(condicional.group(1).strip());
        }
        if (PREPARADAS.matcher(sentencia).matches() || SESION.matcher(sentencia).matches() || LLAVES.matcher(sentencia).matches()) {
            return Optional.empty();
        }
        String s = sentencia;
        if (s.stripLeading().regionMatches(true, 0, "CREATE", 0, 6)) {
            s = MOTOR.matcher(s).replaceFirst(")");
            s = JUEGO.matcher(s).replaceAll("");
            s = COLACION.matcher(s).replaceAll("");
            s = SIN_SIGNO.matcher(s).replaceAll("");
            s = COMENTARIO_COLUMNA.matcher(s).replaceAll("");
            // En H2 los nombres de índice son únicos por esquema (en MySQL, por tabla): se les antepone la tabla.
            var t = TABLA.matcher(s);
            if (t.find()) {
                s = INDICE.matcher(s).replaceAll(m -> java.util.regex.Matcher.quoteReplacement(
                        m.group(1) + " `" + t.group(1) + "_" + m.group(2) + "` ("));
            }
        }
        return Optional.of(s.strip());
    }

    /** Divide el script completo y adapta cada sentencia. */
    public static List<String> adaptarScript(String script) {
        List<String> salida = new ArrayList<>();
        for (String s : ScriptSql.dividir(script)) {
            adaptar(s).ifPresent(salida::add);
        }
        return salida;
    }
}
