package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida inscripciones de familias y estudiantes a talleres de integración de verano en el SIGE.
 */
public final class GestorEscuelaVeranoFamiliar {

    public enum Taller { HUERTO_FAMILIAR, LECTURA_CREATIVA, ROBOTICA_BASICA, DEPORTES }

    public record InscripcionVerano(
            String codigoInscripcion,
            String cueEstudiante,
            Taller taller,
            int integrantesFamilia,
            boolean compromisoAsistencia
    ) {}

    public record ResultadoInscripcion(boolean confirmada, String mensaje) {
        static ResultadoInscripcion aprobar() { return new ResultadoInscripcion(true, "Inscripción de verano confirmada"); }
        static ResultadoInscripcion rechazar(String razon) { return new ResultadoInscripcion(false, razon); }
    }

    private GestorEscuelaVeranoFamiliar() {}

    public static ResultadoInscripcion validar(InscripcionVerano i) {
        Objects.requireNonNull(i, "La inscripción no puede ser nula");
        if (i.codigoInscripcion() == null || !i.codigoInscripcion().matches("^VER-\\d{4}-\\d{4}$")) {
            return ResultadoInscripcion.rechazar("El código debe tener formato VER-YYYY-XXXX");
        }
        if (i.cueEstudiante() == null || !i.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoInscripcion.rechazar("CUE de estudiante inválido");
        }
        if (i.taller() == null || i.integrantesFamilia() < 1 || i.integrantesFamilia() > 6) {
            return ResultadoInscripcion.rechazar("Taller válido y entre 1 y 6 integrantes requeridos");
        }
        if (!i.compromisoAsistencia()) {
            return ResultadoInscripcion.rechazar("Debe confirmar compromiso de asistencia");
        }
        return ResultadoInscripcion.aprobar();
    }
}
