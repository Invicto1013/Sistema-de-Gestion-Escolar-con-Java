package com.unev.sige.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.zip.GZIPOutputStream;

/** Compresión gzip de las respuestas de texto: páginas y hojas de estilo viajan mucho más ligeras. */
final class CompresionWeb {

    /** Por debajo de este tamaño comprimir no compensa. */
    static final int MINIMO_BYTES = 1024;

    private CompresionWeb() { }

    static boolean aceptaGzip(String acceptEncoding) {
        if (acceptEncoding == null) {
            return false;
        }
        for (String parte : acceptEncoding.toLowerCase(Locale.ROOT).split(",")) {
            String p = parte.strip();
            if (p.equals("gzip") || p.equals("*")) {
                return true;
            }
            if (p.startsWith("gzip;")) {
                return !p.replace(" ", "").contains("q=0") || p.replace(" ", "").matches(".*q=0\\.[1-9].*");
            }
        }
        return false;
    }

    static boolean esTexto(String contentType) {
        if (contentType == null) {
            return false;
        }
        String t = contentType.toLowerCase(Locale.ROOT);
        return t.startsWith("text/") || t.contains("json") || t.contains("javascript") || t.contains("svg")
                || t.contains("xml");
    }

    static boolean conviene(String acceptEncoding, String contentType, int bytes) {
        return bytes >= MINIMO_BYTES && esTexto(contentType) && aceptaGzip(acceptEncoding);
    }

    static byte[] comprimir(byte[] datos) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream(Math.max(64, datos.length / 3))) {
            try (GZIPOutputStream gz = new GZIPOutputStream(salida)) {
                gz.write(datos);
            }
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
