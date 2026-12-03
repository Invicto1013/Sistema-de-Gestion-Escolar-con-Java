package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula años de servicio docente y bonificación institucional por antigüedad en el SIGE.
 */
public final class CalculadorAntiguedadDocente {

    public record ResultadoAntiguedad(
            int aniosServicio,
            BigDecimal porcentajeBonificacion,
            BigDecimal montoBonificacion
    ) {}

    private static final BigDecimal TOPE_PCT = new BigDecimal("25.00");
    private static final BigDecimal CIEN = new BigDecimal("100.00");

    private CalculadorAntiguedadDocente() {}

    public static ResultadoAntiguedad calcular(int anioIngreso, int anioReferencia, BigDecimal salarioBase) {
        Objects.requireNonNull(salarioBase);
        if (anioIngreso < 1970 || anioReferencia < anioIngreso) {
            throw new IllegalArgumentException("Rango de años inválido");
        }
        if (salarioBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El salario base debe ser positivo");
        }
        int anios = anioReferencia - anioIngreso;
        int tramos = anios / 3;
        BigDecimal pct = new BigDecimal(tramos * 5).setScale(2, RoundingMode.HALF_UP);
        if (pct.compareTo(TOPE_PCT) > 0) pct = TOPE_PCT;

        BigDecimal monto = salarioBase.multiply(pct).divide(CIEN, 2, RoundingMode.HALF_UP);
        return new ResultadoAntiguedad(anios, pct, monto);
    }
}
