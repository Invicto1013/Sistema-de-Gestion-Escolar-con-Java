package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida solicitudes de homologación de asignaturas cursadas previamente en el SIGE.
 */
public final class ValidadorHomologacionAsignatura {

    private static final BigDecimal NOTA_MINIMA = new BigDecimal("75.00");
    private static final int AFINIDAD_MINIMA_PCT = 80;

    public record SolicitudHomologacion(
            String codigoHomologacion,
            String cueEstudiante,
            String asignaturaOrigen,
            String asignaturaDestino,
            BigDecimal notaObtenida,
            int porcentajeAfinidadTematica
    ) {}

    public record ResultadoValidacion(boolean aprobada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Homologación aprobada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorHomologacionAsignatura() {}

    public static ResultadoValidacion validar(SolicitudHomologacion s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoHomologacion() == null || !s.codigoHomologacion().matches("^HOM-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato HOM-YYYY-XXXX");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (s.asignaturaOrigen() == null || s.asignaturaOrigen().isBlank()
                || s.asignaturaDestino() == null || s.asignaturaDestino().isBlank()) {
            return ResultadoValidacion.rechazar("Las asignaturas de origen y destino son obligatorias");
        }
        if (s.notaObtenida() == null || s.notaObtenida().compareTo(NOTA_MINIMA) < 0) {
            return ResultadoValidacion.rechazar("La nota mínima para homologar es " + NOTA_MINIMA);
        }
        if (s.porcentajeAfinidadTematica() < AFINIDAD_MINIMA_PCT || s.porcentajeAfinidadTematica() > 100) {
            return ResultadoValidacion.rechazar("La afinidad temática debe ser al menos " + AFINIDAD_MINIMA_PCT + "%");
        }
        return ResultadoValidacion.aprobar();
    }
}
