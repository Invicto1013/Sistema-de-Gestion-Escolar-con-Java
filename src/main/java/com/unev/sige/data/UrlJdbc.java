package com.unev.sige.data;

/** Ajustes a la URL JDBC para que una base lenta o caída no deje la aplicación colgada. */
public final class UrlJdbc {

    static final String CONEXION_MS = "10000";
    static final String LECTURA_MS = "60000";

    private UrlJdbc() { }

    /**
     * Agrega connectTimeout y socketTimeout a una URL de MySQL si no los trae. Respeta lo que el usuario
     * ya escribió y deja intactas las URL que no son de MySQL.
     */
    public static String conTiempos(String url) {
        if (url == null || !url.regionMatches(true, 0, "jdbc:mysql:", 0, 11)) {
            return url;
        }
        String resultado = url;
        resultado = agregar(resultado, "connectTimeout", CONEXION_MS);
        resultado = agregar(resultado, "socketTimeout", LECTURA_MS);
        return resultado;
    }

    private static String agregar(String url, String clave, String valor) {
        String minus = url.toLowerCase(java.util.Locale.ROOT);
        if (minus.contains("?" + clave.toLowerCase(java.util.Locale.ROOT) + "=")
                || minus.contains("&" + clave.toLowerCase(java.util.Locale.ROOT) + "=")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + clave + "=" + valor;
    }
}
