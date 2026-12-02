package com.unev.sige.model;

/**
 * Situación referencial de promoción de un estudiante al cierre del año. Los umbrales son los de este centro
 * (constantes aquí) y no sustituyen el reglamento oficial: sirven para orientar a la dirección.
 */
public final class ValidadorPromocionEstudiante {

    public static final double ASISTENCIA_MINIMA = 75.0;
    public static final int MAX_REPROBADAS_RECUPERACION = 2;

    public enum Situacion { PROMOVIDO, RECUPERACION, NO_PROMOVIDO }

    public record Resultado(Situacion situacion, String motivo) { }

    private ValidadorPromocionEstudiante() { }

    public static Resultado evaluar(int totalAsignaturas, int reprobadas, double asistencia, double promedioGeneral) {
        if (totalAsignaturas <= 0) throw new IllegalArgumentException("El total de asignaturas debe ser positivo.");
        if (reprobadas < 0 || reprobadas > totalAsignaturas) throw new IllegalArgumentException("Las reprobadas deben estar entre 0 y el total de asignaturas.");
        if (asistencia < 0 || asistencia > 100) throw new IllegalArgumentException("La asistencia debe estar entre 0 y 100.");
        if (promedioGeneral < 0 || promedioGeneral > 100) throw new IllegalArgumentException("El promedio debe estar entre 0 y 100.");
        if (asistencia < ASISTENCIA_MINIMA)
            return new Resultado(Situacion.NO_PROMOVIDO, "La asistencia (" + asistencia + " %) está por debajo del " + ASISTENCIA_MINIMA + " % exigido.");
        if (reprobadas == 0) {
            return EscalaCalificaciones.aprueba(promedioGeneral)
                    ? new Resultado(Situacion.PROMOVIDO, "Aprobó todas las asignaturas con asistencia suficiente.")
                    : new Resultado(Situacion.RECUPERACION, "Aprobó las asignaturas, pero el promedio general no alcanza la nota mínima.");
        }
        if (reprobadas <= MAX_REPROBADAS_RECUPERACION)
            return new Resultado(Situacion.RECUPERACION, "Tiene " + reprobadas + " asignatura(s) reprobada(s): puede ir a recuperación.");
        return new Resultado(Situacion.NO_PROMOVIDO, "Tiene " + reprobadas + " asignaturas reprobadas (el máximo para recuperación es " + MAX_REPROBADAS_RECUPERACION + ").");
    }
}
