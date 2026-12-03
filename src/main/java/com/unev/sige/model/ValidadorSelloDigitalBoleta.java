package com.unev.sige.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Valida códigos de sello digital institucional aplicados a boletas y récords de notas en el SIGE.
 */
public final class ValidadorSelloDigitalBoleta {

    private static final Pattern PATRON = Pattern.compile("^SELLO-[A-Z0-9]{4}-[A-Z0-9]{4}$");

    private ValidadorSelloDigitalBoleta() {}

    public static boolean esSelloValido(String codigoSello) {
        return codigoSello != null && PATRON.matcher(codigoSello.trim()).matches();
    }

    public static String generarSello(String bloqueA, String bloqueB) {
        Objects.requireNonNull(bloqueA);
        Objects.requireNonNull(bloqueB);
        String a = bloqueA.trim().toUpperCase();
        String b = bloqueB.trim().toUpperCase();
        String sello = "SELLO-" + a + "-" + b;
        if (!esSelloValido(sello)) {
            throw new IllegalArgumentException("Cada bloque del sello debe tener exactamente 4 caracteres alfanuméricos");
        }
        return sello;
    }
}
