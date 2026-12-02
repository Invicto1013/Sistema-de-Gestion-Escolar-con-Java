package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida sugerencias registradas por padres y tutores en el buzón institucional del SIGE.
 */
public final class ValidadorBuzonSugerenciasFamiliar {

    public enum Categoria { ACADEMICO, INFRAESTRUCTURA, CONVIVENCIA, TRANSPORTE, COMEDOR }

    public record Sugerencia(
            String codigoSugerencia,
            Categoria categoria,
            String detalle,
            boolean aceptaSeguimiento
    ) {}

    public record ResultadoValidacion(boolean recibida, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Sugerencia registrada para seguimiento"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorBuzonSugerenciasFamiliar() {}

    public static ResultadoValidacion validar(Sugerencia s) {
        Objects.requireNonNull(s, "La sugerencia no puede ser nula");
        if (s.codigoSugerencia() == null || !s.codigoSugerencia().matches("^SUG-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato SUG-YYYY-XXXX");
        }
        if (s.categoria() == null) {
            return ResultadoValidacion.rechazar("La categoría es obligatoria");
        }
        if (s.detalle() == null || s.detalle().trim().length() < 15) {
            return ResultadoValidacion.rechazar("El detalle debe tener al menos 15 caracteres");
        }
        return ResultadoValidacion.aprobar();
    }
}
