package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula el índice de asistencia semestral ponderando dos tardanzas como una inasistencia en el SIGE.
 */
public final class CalculadorIndiceAsistenciaSemestral {

    public enum CondicionAsistencia { EXCELENTE, REGULAR, RIESGO }

    public record ResultadoAsistencia(
            BigDecimal porcentajeEfectivo,
            BigDecimal faltasEquivalentes,
            CondicionAsistencia condicion
    ) {}

    private static final BigDecimal MEDIO = new BigDecimal("0.50");
    private static final BigDecimal CIEN = new BigDecimal("100.00");

    private CalculadorIndiceAsistenciaSemestral() {}

    public static ResultadoAsistencia calcular(int totalClases, int ausencias, int tardanzas) {
        if (totalClases <= 0) throw new IllegalArgumentException("Total de clases debe ser positivo");
        if (ausencias < 0 || tardanzas < 0 || ausencias > totalClases) {
            throw new IllegalArgumentException("Conteos de asistencia inválidos");
        }
        BigDecimal equivalentes = new BigDecimal(ausencias)
                .add(new BigDecimal(tardanzas).multiply(MEDIO))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal efectivas = new BigDecimal(totalClases).subtract(equivalentes);
        if (efectivas.compareTo(BigDecimal.ZERO) < 0) efectivas = BigDecimal.ZERO;

        BigDecimal pct = efectivas.divide(new BigDecimal(totalClases), 4, RoundingMode.HALF_UP)
                .multiply(CIEN).setScale(2, RoundingMode.HALF_UP);

        CondicionAsistencia cond;
        if (pct.compareTo(new BigDecimal("92.00")) >= 0) cond = CondicionAsistencia.EXCELENTE;
        else if (pct.compareTo(new BigDecimal("80.00")) >= 0) cond = CondicionAsistencia.REGULAR;
        else cond = CondicionAsistencia.RIESGO;

        return new ResultadoAsistencia(pct, equivalentes, cond);
    }
}
