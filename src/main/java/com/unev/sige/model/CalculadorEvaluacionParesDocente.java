package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula el resultado de la evaluación formativa entre pares docentes en el SIGE.
 */
public final class CalculadorEvaluacionParesDocente {

    public enum NivelDesempeno { DESTACADO, COMPETENTE, EN_DESARROLLO }

    public record ResultadoPares(BigDecimal promedio, NivelDesempeno nivel) {}

    private CalculadorEvaluacionParesDocente() {}

    public static ResultadoPares calcular(int planificacion, int didactica, int climaAula, int evaluacion) {
        validarCriterio(planificacion, "Planificación");
        validarCriterio(didactica, "Didáctica");
        validarCriterio(climaAula, "Clima de aula");
        validarCriterio(evaluacion, "Evaluación");

        BigDecimal promedio = new BigDecimal(planificacion + didactica + climaAula + evaluacion)
                .divide(new BigDecimal("4"), 2, RoundingMode.HALF_UP);

        NivelDesempeno nivel;
        if (promedio.compareTo(new BigDecimal("4.30")) >= 0) nivel = NivelDesempeno.DESTACADO;
        else if (promedio.compareTo(new BigDecimal("3.30")) >= 0) nivel = NivelDesempeno.COMPETENTE;
        else nivel = NivelDesempeno.EN_DESARROLLO;

        return new ResultadoPares(promedio, nivel);
    }

    private static void validarCriterio(int valor, String nombre) {
        if (valor < 1 || valor > 5) {
            throw new IllegalArgumentException(nombre + " debe estar entre 1 y 5");
        }
    }
}
