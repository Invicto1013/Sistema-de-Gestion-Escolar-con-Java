package com.unev.sige.web;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda en memoria los archivos estáticos del programa (se leen del JAR una sola vez) y les calcula un ETag,
 * para responder 304 cuando el navegador ya tiene la versión vigente.
 */
final class RecursosEstaticos {

    record Recurso(byte[] datos, String etag) { }

    private static final Map<String, Recurso> CACHE = new ConcurrentHashMap<>();

    private RecursosEstaticos() { }

    static Recurso cargar(Class<?> base, String ruta) throws IOException {
        Recurso existente = CACHE.get(ruta);
        if (existente != null) {
            return existente;
        }
        try (InputStream in = base.getResourceAsStream(ruta)) {
            if (in == null) {
                return null;
            }
            byte[] datos = in.readAllBytes();
            Recurso r = new Recurso(datos, etag(datos));
            CACHE.put(ruta, r);
            return r;
        }
    }

    static String etag(byte[] datos) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(datos);
            return "\"" + HexFormat.of().formatHex(h, 0, 12) + "\"";
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** true si el If-None-Match del navegador incluye el ETag actual (o es "*"). */
    static boolean coincide(String ifNoneMatch, String etag) {
        if (ifNoneMatch == null || etag == null) {
            return false;
        }
        for (String candidato : ifNoneMatch.split(",")) {
            String c = candidato.strip();
            if (c.startsWith("W/")) {
                c = c.substring(2);
            }
            if (c.equals("*") || c.equals(etag)) {
                return true;
            }
        }
        return false;
    }

    static String comoTexto(Recurso r) {
        return new String(r.datos(), StandardCharsets.UTF_8);
    }
}
