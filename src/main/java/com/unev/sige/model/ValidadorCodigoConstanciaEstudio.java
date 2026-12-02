package com.unev.sige.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Valida códigos de constancias de estudio emitidas por secretaría académica en el SIGE.
 */
public final class ValidadorCodigoConstanciaEstudio {

    private static final Pattern PATRON = Pattern.compile("^CONST-\\d{4}-\\d{5}$");

    private ValidadorCodigoConstanciaEstudio() {}

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON.matcher(codigo.trim()).matches();
    }

    public static String generarDetalle(String codigo, String cueEstudiante, String grado, String periodo) {
        Objects.requireNonNull(cueEstudiante);
        Objects.requireNonNull(grado);
        Objects.requireNonNull(periodo);
        if (!esCodigoValido(codigo)) {
            throw new IllegalArgumentException("Formato esperado: CONST-YYYY-XXXXX");
        }
        if (!cueEstudiante.startsWith("SIGE-") || grado.isBlank() || periodo.isBlank()) {
            throw new IllegalArgumentException("CUE, grado y período son obligatorios");
        }
        return "Constancia " + codigo.trim() + " | Estudiante: " + cueEstudiante.trim()
                + " | Grado: " + grado.trim() + " | Período: " + periodo.trim();
    }
}
