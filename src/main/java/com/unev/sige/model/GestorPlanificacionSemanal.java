package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida la entrega completa de la planificación semanal de clases por parte del docente en el SIGE.
 */
public final class GestorPlanificacionSemanal {

    public record PlanSemanal(
            String codigoPlan,
            String codigoDocente,
            String asignatura,
            LocalDate lunesSemana,
            boolean tieneObjetivos,
            boolean tieneActividades,
            boolean tieneEvaluacion
    ) {}

    public record ResultadoValidacion(boolean aprobado, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Planificación semanal completa"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private GestorPlanificacionSemanal() {}

    public static ResultadoValidacion validar(PlanSemanal p) {
        Objects.requireNonNull(p, "El plan no puede ser nulo");
        if (p.codigoPlan() == null || !p.codigoPlan().matches("^PLN-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato PLN-YYYY-XXXX");
        }
        if (p.codigoDocente() == null || p.codigoDocente().isBlank() || p.asignatura() == null || p.asignatura().isBlank()) {
            return ResultadoValidacion.rechazar("Docente y asignatura son obligatorios");
        }
        if (p.lunesSemana() == null) {
            return ResultadoValidacion.rechazar("La fecha de inicio de semana es obligatoria");
        }
        if (!p.tieneObjetivos() || !p.tieneActividades() || !p.tieneEvaluacion()) {
            return ResultadoValidacion.rechazar("La planificación debe incluir objetivos, actividades y evaluación");
        }
        return ResultadoValidacion.aprobar();
    }
}
