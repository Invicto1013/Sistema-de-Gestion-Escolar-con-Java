package com.unev.sige.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Valida y normaliza códigos de expedientes digitales institucionales en el SIGE.
 */
public final class ValidadorCodigoExpedienteDigital {

    private static final Pattern PATRON = Pattern.compile("^EXP-\\d{4}-\\d{5}$");

    private ValidadorCodigoExpedienteDigital() {}

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON.matcher(codigo.trim().toUpperCase()).matches();
    }

    public static String normalizar(String codigo) {
        Objects.requireNonNull(codigo, "El código no puede ser nulo");
        String norm = codigo.trim().toUpperCase();
        if (!esCodigoValido(norm)) {
            throw new IllegalArgumentException("Formato esperado: EXP-YYYY-XXXXX");
        }
        return norm;
    }
}
