package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula la nota final ponderada de tres trimestres (30%, 35%, 35%) en el SIGE.
 */
public final class CalculadorPonderacionTrimestral {

    public enum EstadoFinal { APROBADO, RECUPERACION, REPROBADO }

    public record ResultadoTrimestral(BigDecimal notaFinal, EstadoFinal estado) {}

    private static final BigDecimal P1 = new BigDecimal("0.30");
    private static final BigDecimal P2 = new BigDecimal("0.35");
    private static final BigDecimal P3 = new BigDecimal("0.35");

    private CalculadorPonderacionTrimestral() {}

    public static ResultadoTrimestral calcular(BigDecimal t1, BigDecimal t2, BigDecimal t3) {
        validarNota(t1, "Trimestre 1");
        validarNota(t2, "Trimestre 2");
        validarNota(t3, "Trimestre 3");

        BigDecimal nota = t1.multiply(P1)
                .add(t2.multiply(P2))
                .add(t3.multiply(P3))
                .setScale(2, RoundingMode.HALF_UP);

        EstadoFinal estado;
        if (nota.compareTo(new BigDecimal("70.00")) >= 0) estado = EstadoFinal.APROBADO;
        else if (nota.compareTo(new BigDecimal("50.00")) >= 0) estado = EstadoFinal.RECUPERACION;
        else estado = EstadoFinal.REPROBADO;

        return new ResultadoTrimestral(nota, estado);
    }

    private static void validarNota(BigDecimal n, String etiqueta) {
        Objects.requireNonNull(n, etiqueta + " no puede ser nulo");
        if (n.compareTo(BigDecimal.ZERO) < 0 || n.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(etiqueta + " fuera de rango [0, 100]");
        }
    }
}
