package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida postulaciones a becas por mérito deportivo o artístico-cultural en el SIGE.
 */
public final class ValidadorBecaDeportivaCultural {

    public enum Disciplina { ATLETISMO, BALONCESTO, VOLEIBOL, MUSICA, DANZA, TEATRO, AJEDREZ }

    private static final BigDecimal INDICE_MINIMO = new BigDecimal("78.00");

    public record PostulacionBeca(
            String codigoPostulacion,
            String cueEstudiante,
            Disciplina disciplina,
            BigDecimal indiceAcademico,
            boolean disciplinaEjemplar,
            boolean representaAlCentro
    ) {}

    public record ResultadoPostulacion(boolean elegible, String mensaje) {
        static ResultadoPostulacion aprobar() { return new ResultadoPostulacion(true, "Postulación elegible para beca"); }
        static ResultadoPostulacion rechazar(String razon) { return new ResultadoPostulacion(false, razon); }
    }

    private ValidadorBecaDeportivaCultural() {}

    public static ResultadoPostulacion validar(PostulacionBeca p) {
        Objects.requireNonNull(p, "La postulación no puede ser nula");
        if (p.codigoPostulacion() == null || !p.codigoPostulacion().matches("^BDC-\\d{4}-\\d{4}$")) {
            return ResultadoPostulacion.rechazar("El código debe tener formato BDC-YYYY-XXXX");
        }
        if (p.cueEstudiante() == null || !p.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoPostulacion.rechazar("CUE de estudiante inválido");
        }
        if (p.disciplina() == null) {
            return ResultadoPostulacion.rechazar("La disciplina es obligatoria");
        }
        if (p.indiceAcademico() == null || p.indiceAcademico().compareTo(INDICE_MINIMO) < 0) {
            return ResultadoPostulacion.rechazar("Se requiere índice académico mínimo de " + INDICE_MINIMO);
        }
        if (!p.disciplinaEjemplar() || !p.representaAlCentro()) {
            return ResultadoPostulacion.rechazar("Debe mantener conducta ejemplar y representar al centro");
        }
        return ResultadoPostulacion.aprobar();
    }
}
