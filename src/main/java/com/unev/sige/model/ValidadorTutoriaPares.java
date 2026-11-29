package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida asignaciones del programa de tutoría entre pares (estudiantes mentores y tutorados) en el SIGE.
 */
public final class ValidadorTutoriaPares {

    private static final BigDecimal INDICE_MINIMO_TUTOR = new BigDecimal("88.00");
    private static final int MAX_TUTORADOS_POR_TUTOR = 3;

    public record AsignacionTutoria(
            String codigoTutoria,
            String cueTutor,
            String cueTutorado,
            String asignatura,
            BigDecimal indiceTutor,
            int tutoradosActivos,
            int sesionesSemanales
    ) {}

    public record ResultadoValidacion(boolean aprobada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Tutoría entre pares aprobada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorTutoriaPares() {}

    public static ResultadoValidacion validar(AsignacionTutoria a) {
        Objects.requireNonNull(a, "La asignación no puede ser nula");
        if (a.codigoTutoria() == null || !a.codigoTutoria().matches("^TUT-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato TUT-YYYY-XXXX");
        }
        if (a.cueTutor() == null || a.cueTutorado() == null || a.cueTutor().equals(a.cueTutorado())) {
            return ResultadoValidacion.rechazar("El tutor y el tutorado deben ser estudiantes distintos");
        }
        if (a.asignatura() == null || a.asignatura().isBlank()) {
            return ResultadoValidacion.rechazar("La asignatura es obligatoria");
        }
        if (a.indiceTutor() == null || a.indiceTutor().compareTo(INDICE_MINIMO_TUTOR) < 0) {
            return ResultadoValidacion.rechazar("El tutor debe tener índice mínimo de " + INDICE_MINIMO_TUTOR);
        }
        if (a.tutoradosActivos() >= MAX_TUTORADOS_POR_TUTOR) {
            return ResultadoValidacion.rechazar("El tutor alcanzó el máximo de " + MAX_TUTORADOS_POR_TUTOR + " tutorados");
        }
        if (a.sesionesSemanales() < 1 || a.sesionesSemanales() > 4) {
            return ResultadoValidacion.rechazar("Las sesiones semanales deben estar entre 1 y 4");
        }
        return ResultadoValidacion.aprobar();
    }
}
