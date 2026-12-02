package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida la conformación reglamentaria de comités de padres por curso en el SIGE.
 */
public final class ValidadorComitePadresCurso {

    public record DirectivaComite(
            String codigoComite,
            String curso,
            String presidente,
            String secretario,
            String tesorero
    ) {}

    public record ResultadoValidacion(boolean valido, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Comité de padres válido"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorComitePadresCurso() {}

    public static ResultadoValidacion validar(DirectivaComite d) {
        Objects.requireNonNull(d, "La directiva no puede ser nula");
        if (d.codigoComite() == null || !d.codigoComite().matches("^CPC-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato CPC-YYYY-XXXX");
        }
        if (d.curso() == null || d.curso().isBlank()) {
            return ResultadoValidacion.rechazar("El curso es obligatorio");
        }
        if (esVacio(d.presidente()) || esVacio(d.secretario()) || esVacio(d.tesorero())) {
            return ResultadoValidacion.rechazar("Presidente, secretario y tesorero son obligatorios");
        }
        String p = d.presidente().trim();
        String s = d.secretario().trim();
        String t = d.tesorero().trim();
        if (p.equalsIgnoreCase(s) || p.equalsIgnoreCase(t) || s.equalsIgnoreCase(t)) {
            return ResultadoValidacion.rechazar("Los tres cargos deben corresponder a personas distintas");
        }
        return ResultadoValidacion.aprobar();
    }

    private static boolean esVacio(String s) {
        return s == null || s.isBlank();
    }
}
