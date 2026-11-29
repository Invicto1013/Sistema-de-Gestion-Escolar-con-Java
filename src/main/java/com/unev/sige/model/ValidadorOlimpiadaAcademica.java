package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida inscripciones de estudiantes a olimpiadas académicas institucionales o intercolegiales en el SIGE.
 */
public final class ValidadorOlimpiadaAcademica {

    public enum AreaOlimpiada { MATEMATICA, FISICA, QUIMICA, BIOLOGIA, HISTORIA, INFORMATICA }

    private static final BigDecimal PROMEDIO_MINIMO = new BigDecimal("85.00");

    public record InscripcionOlimpiada(
            String codigoInscripcion,
            String cueEstudiante,
            AreaOlimpiada area,
            BigDecimal promedioArea,
            int grado,
            boolean avalDocente
    ) {}

    public record ResultadoValidacion(boolean aprobada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Inscripción a olimpiada aprobada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorOlimpiadaAcademica() {}

    public static ResultadoValidacion validar(InscripcionOlimpiada i) {
        Objects.requireNonNull(i, "La inscripción no puede ser nula");
        if (i.codigoInscripcion() == null || !i.codigoInscripcion().matches("^OLI-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato OLI-YYYY-XXXX");
        }
        if (i.cueEstudiante() == null || !i.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (i.area() == null) {
            return ResultadoValidacion.rechazar("El área de competencia es obligatoria");
        }
        if (i.promedioArea() == null || i.promedioArea().compareTo(PROMEDIO_MINIMO) < 0) {
            return ResultadoValidacion.rechazar("El promedio en el área debe ser al menos " + PROMEDIO_MINIMO);
        }
        if (i.grado() < 1 || i.grado() > 12) {
            return ResultadoValidacion.rechazar("Grado fuera de rango [1, 12]");
        }
        if (!i.avalDocente()) {
            return ResultadoValidacion.rechazar("Se requiere aval del docente del área");
        }
        return ResultadoValidacion.aprobar();
    }
}
