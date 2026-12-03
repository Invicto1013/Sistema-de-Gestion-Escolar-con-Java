package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida la elegibilidad de un estudiante para exoneración de examen final en el SIGE.
 */
public final class ValidadorExoneracionExamenFinal {

    private static final BigDecimal PROMEDIO_MINIMO = new BigDecimal("92.00");
    private static final BigDecimal ASISTENCIA_MINIMA = new BigDecimal("95.00");

    public record SolicitudExoneracion(
            String codigoExoneracion,
            String cueEstudiante,
            BigDecimal promedioParciales,
            BigDecimal porcentajeAsistencia,
            int faltasGraves
    ) {}

    public record ResultadoExoneracion(boolean exonerado, String mensaje) {
        static ResultadoExoneracion aprobar() { return new ResultadoExoneracion(true, "Elegible para exoneración"); }
        static ResultadoExoneracion rechazar(String razon) { return new ResultadoExoneracion(false, razon); }
    }

    private ValidadorExoneracionExamenFinal() {}

    public static ResultadoExoneracion evaluar(SolicitudExoneracion s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoExoneracion() == null || !s.codigoExoneracion().matches("^EXO-\\d{4}-\\d{4}$")) {
            return ResultadoExoneracion.rechazar("El código debe tener formato EXO-YYYY-XXXX");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoExoneracion.rechazar("CUE de estudiante inválido");
        }
        if (s.promedioParciales() == null || s.promedioParciales().compareTo(PROMEDIO_MINIMO) < 0) {
            return ResultadoExoneracion.rechazar("Requiere promedio mínimo de " + PROMEDIO_MINIMO);
        }
        if (s.porcentajeAsistencia() == null || s.porcentajeAsistencia().compareTo(ASISTENCIA_MINIMA) < 0) {
            return ResultadoExoneracion.rechazar("Requiere asistencia mínima de " + ASISTENCIA_MINIMA + "%");
        }
        if (s.faltasGraves() > 0) {
            return ResultadoExoneracion.rechazar("No debe registrar faltas disciplinarias graves");
        }
        return ResultadoExoneracion.aprobar();
    }
}
