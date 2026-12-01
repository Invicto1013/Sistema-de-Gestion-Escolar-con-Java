package com.unev.sige.model;

/**
 * Nota que necesita un estudiante en el examen final para aprobar, con los pesos de {@link EscalaCalificaciones}
 * (parcial 1, parcial 2 y examen final) y la nota mínima de aprobación vigente.
 */
public final class CalculadorNotaNecesaria {

    public enum Situacion { YA_APROBADO, POSIBLE, IMPOSIBLE }

    /**
     * @param notaNecesaria  mínimo en el final (0 si ya aprueba; puede pasar de 100 si no es posible)
     * @param maximoPosible  nota final más alta que se puede lograr sacando 100 en el examen
     */
    public record Resultado(double notaNecesaria, double maximoPosible, Situacion situacion) { }

    private CalculadorNotaNecesaria() { }

    public static Resultado calcular(double parcial1, double parcial2) {
        validar(parcial1, "parcial 1");
        validar(parcial2, "parcial 2");
        double acumulado = EscalaCalificaciones.PESO_PARCIAL1 * parcial1 + EscalaCalificaciones.PESO_PARCIAL2 * parcial2;
        double maximo = redondear(acumulado + EscalaCalificaciones.PESO_EXAMEN_FINAL * 100.0);
        double necesaria = (EscalaCalificaciones.NOTA_MINIMA_APROBAR - acumulado) / EscalaCalificaciones.PESO_EXAMEN_FINAL;
        necesaria = redondear(necesaria);
        if (necesaria <= 0) return new Resultado(0, maximo, Situacion.YA_APROBADO);
        if (necesaria > 100.0) return new Resultado(necesaria, maximo, Situacion.IMPOSIBLE);
        return new Resultado(necesaria, maximo, Situacion.POSIBLE);
    }

    private static void validar(double nota, String nombre) {
        if (nota < 0 || nota > 100) throw new IllegalArgumentException("La nota de " + nombre + " debe estar entre 0 y 100.");
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
