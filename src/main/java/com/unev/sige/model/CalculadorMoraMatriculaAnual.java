package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el recargo progresivo y saldo total de matrícula anual vencida en el SIGE.
 */
public final class CalculadorMoraMatriculaAnual {

    public record ResultadoMora(
            BigDecimal saldoBase,
            int diasVencidos,
            BigDecimal recargoMora,
            BigDecimal totalAPagar
    ) {}

    private static final BigDecimal TASA_POR_TRAMO = new BigDecimal("0.02");
    private static final BigDecimal TOPE_RECARGO = new BigDecimal("0.20");

    private CalculadorMoraMatriculaAnual() {}

    public static ResultadoMora calcular(BigDecimal saldoBase, int diasVencidos) {
        Objects.requireNonNull(saldoBase);
        if (saldoBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El saldo base debe ser positivo");
        }
        if (diasVencidos < 0) {
            throw new IllegalArgumentException("Los días vencidos no pueden ser negativos");
        }
        int tramos = diasVencidos == 0 ? 0 : ((diasVencidos - 1) / 15) + 1;
        BigDecimal tasa = TASA_POR_TRAMO.multiply(new BigDecimal(tramos));
        if (tasa.compareTo(TOPE_RECARGO) > 0) tasa = TOPE_RECARGO;

        BigDecimal base = saldoBase.setScale(2, RoundingMode.HALF_UP);
        BigDecimal mora = base.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
        return new ResultadoMora(base, diasVencidos, mora, base.add(mora).setScale(2, RoundingMode.HALF_UP));
    }
}
