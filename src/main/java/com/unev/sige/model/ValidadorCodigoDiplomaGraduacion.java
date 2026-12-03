package com.unev.sige.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Valida códigos de diplomas de graduación y genera referencia de emisión en el SIGE.
 */
public final class ValidadorCodigoDiplomaGraduacion {

    private static final Pattern PATRON = Pattern.compile("^DIP-\\d{4}-\\d{5}$");

    private ValidadorCodigoDiplomaGraduacion() {}

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON.matcher(codigo.trim().toUpperCase()).matches();
    }

    public static String emitirReferencia(String codigo, String cueGraduando, String promocion) {
        Objects.requireNonNull(cueGraduando);
        Objects.requireNonNull(promocion);
        if (!esCodigoValido(codigo)) {
            throw new IllegalArgumentException("Formato esperado: DIP-YYYY-XXXXX");
        }
        if (!cueGraduando.startsWith("SIGE-") || promocion.isBlank()) {
            throw new IllegalArgumentException("CUE de graduando y promoción son obligatorios");
        }
        return "Diploma " + codigo.trim().toUpperCase() + " | CUE: " + cueGraduando.trim()
                + " | Promoción: " + promocion.trim();
    }
}
