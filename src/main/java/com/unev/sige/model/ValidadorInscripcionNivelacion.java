package com.unev.sige.model;

import java.util.List;
import java.util.Objects;

/**
 * Valida inscripciones a cursos de nivelación académica (máximo 2 asignaturas por período) en el SIGE.
 */
public final class ValidadorInscripcionNivelacion {

    private static final int MAX_ASIGNATURAS = 2;

    public record SolicitudNivelacion(
            String codigoNivelacion,
            String cueEstudiante,
            List<String> asignaturas,
            boolean autorizadoPorDireccion
    ) {}

    public record ResultadoValidacion(boolean admitido, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Inscripción a nivelación admitida"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorInscripcionNivelacion() {}

    public static ResultadoValidacion validar(SolicitudNivelacion s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoNivelacion() == null || !s.codigoNivelacion().matches("^NIV-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato NIV-YYYY-XXXX");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (s.asignaturas() == null || s.asignaturas().isEmpty() || s.asignaturas().size() > MAX_ASIGNATURAS) {
            return ResultadoValidacion.rechazar("Solo se permiten entre 1 y " + MAX_ASIGNATURAS + " asignaturas");
        }
        if (!s.autorizadoPorDireccion()) {
            return ResultadoValidacion.rechazar("Se requiere autorización de dirección académica");
        }
        return ResultadoValidacion.aprobar();
    }
}
