package com.unev.sige.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Divide un script SQL en sentencias sueltas para ejecutarlas por JDBC. Respeta textos entre comillas
 * (' " `), comentarios de línea (-- y #) y de bloque (/* ... *&#47;), y descarta las sentencias USE,
 * porque la conexión ya apunta a la base configurada.
 */
public final class ScriptSql {

    private ScriptSql() { }

    public static List<String> dividir(String script) {
        List<String> sentencias = new ArrayList<>();
        if (script == null) {
            return sentencias;
        }
        StringBuilder actual = new StringBuilder();
        int i = 0;
        int n = script.length();
        while (i < n) {
            char c = script.charAt(i);
            char sig = i + 1 < n ? script.charAt(i + 1) : '\0';
            if (c == '-' && sig == '-' && (i + 2 >= n || Character.isWhitespace(script.charAt(i + 2)))) {
                i = finDeLinea(script, i);
            } else if (c == '#') {
                i = finDeLinea(script, i);
            } else if (c == '/' && sig == '*') {
                int fin = script.indexOf("*/", i + 2);
                i = fin < 0 ? n : fin + 2;
                actual.append(' ');
            } else if (c == '\'' || c == '"' || c == '`') {
                int fin = cierreDeTexto(script, i, c);
                actual.append(script, i, fin);
                i = fin;
            } else if (c == ';') {
                agregar(sentencias, actual);
                i++;
            } else {
                actual.append(c);
                i++;
            }
        }
        agregar(sentencias, actual);
        return sentencias;
    }

    private static int finDeLinea(String s, int desde) {
        int fin = s.indexOf('\n', desde);
        return fin < 0 ? s.length() : fin;
    }

    /** Posición justo después de la comilla que cierra el texto abierto en {@code inicio}. */
    private static int cierreDeTexto(String s, int inicio, char comilla) {
        int i = inicio + 1;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && comilla != '`') {
                i += 2;
                continue;
            }
            if (c == comilla) {
                if (i + 1 < s.length() && s.charAt(i + 1) == comilla) {
                    i += 2;
                    continue;
                }
                return i + 1;
            }
            i++;
        }
        return s.length();
    }

    private static void agregar(List<String> lista, StringBuilder sb) {
        String s = sb.toString().strip();
        sb.setLength(0);
        if (s.isEmpty()) {
            return;
        }
        if (s.toUpperCase(Locale.ROOT).startsWith("USE ")) {
            return;
        }
        lista.add(s);
    }
}
