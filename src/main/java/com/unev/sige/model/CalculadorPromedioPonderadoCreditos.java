package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Calcula el promedio ponderado por créditos académicos y clasifica el rendimiento en el SIGE.
 */
public final class CalculadorPromedioPonderadoCreditos {

    public enum NivelRendimiento { SOBRESALIENTE, BUENO, REGULAR, BAJO }

    public record MateriaConCredito(BigDecimal nota, int creditos) {
        public MateriaConCredito {
            Objects.requireNonNull(nota);
            if (nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Nota fuera de rango [0, 100]");
            }
            if (creditos < 1 || creditos > 10) {
                throw new IllegalArgumentException("Créditos fuera de rango [1, 10]");
            }
        }
    }

    public record ResultadoPromedio(int totalCreditos, BigDecimal promedioPonderado, NivelRendimiento nivel) {}

    private CalculadorPromedioPonderadoCreditos() {}

    public static ResultadoPromedio calcular(List<MateriaConCredito> materias) {
        Objects.requireNonNull(materias, "La lista no puede ser nula");
        if (materias.isEmpty()) throw new IllegalArgumentException("Debe incluir al menos una materia");

        BigDecimal sumaPonderada = BigDecimal.ZERO;
        int totalCreditos = 0;
        for (MateriaConCredito m : materias) {
            Objects.requireNonNull(m);
            sumaPonderada = sumaPonderada.add(m.nota().multiply(new BigDecimal(m.creditos())));
            totalCreditos += m.creditos();
        }

        BigDecimal promedio = sumaPonderada.divide(new BigDecimal(totalCreditos), 2, RoundingMode.HALF_UP);
        NivelRendimiento nivel;
        if (promedio.compareTo(new BigDecimal("90.00")) >= 0) nivel = NivelRendimiento.SOBRESALIENTE;
        else if (promedio.compareTo(new BigDecimal("80.00")) >= 0) nivel = NivelRendimiento.BUENO;
        else if (promedio.compareTo(new BigDecimal("70.00")) >= 0) nivel = NivelRendimiento.REGULAR;
        else nivel = NivelRendimiento.BAJO;

        return new ResultadoPromedio(totalCreditos, promedio, nivel);
    }
}
