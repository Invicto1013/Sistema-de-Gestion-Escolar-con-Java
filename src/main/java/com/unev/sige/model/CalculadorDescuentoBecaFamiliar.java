package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el descuento combinado en matrícula escolar por beca académica y hermanos inscritos en el SIGE.
 */
public final class CalculadorDescuentoBecaFamiliar {

    private static final BigDecimal TOPE_DESCUENTO_PCT = new BigDecimal("80.00");
    private static final BigDecimal CIEN = new BigDecimal("100.00");

    public record ResultadoDescuento(
            BigDecimal montoOriginal,
            BigDecimal porcentajeDescuentoTotal,
            BigDecimal montoDescontado,
            BigDecimal montoFinalPagar
    ) {}

    private CalculadorDescuentoBecaFamiliar() {}

    public static ResultadoDescuento calcular(BigDecimal montoMatricula, BigDecimal porcentajeBeca, int hermanosInscritos) {
        Objects.requireNonNull(montoMatricula);
        Objects.requireNonNull(porcentajeBeca);
        if (montoMatricula.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto de matrícula debe ser positivo");
        }
        if (porcentajeBeca.compareTo(BigDecimal.ZERO) < 0 || porcentajeBeca.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException("Porcentaje de beca inválido");
        }
        if (hermanosInscritos < 0) {
            throw new IllegalArgumentException("La cantidad de hermanos no puede ser negativa");
        }

        BigDecimal descuentoHermanos = new BigDecimal(Math.min(hermanosInscritos, 3) * 5);
        BigDecimal totalPct = porcentajeBeca.add(descuentoHermanos);
        if (totalPct.compareTo(TOPE_DESCUENTO_PCT) > 0) {
            totalPct = TOPE_DESCUENTO_PCT;
        }
        totalPct = totalPct.setScale(2, RoundingMode.HALF_UP);

        BigDecimal descontado = montoMatricula.multiply(totalPct)
                .divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal finalPagar = montoMatricula.subtract(descontado).setScale(2, RoundingMode.HALF_UP);

        return new ResultadoDescuento(
                montoMatricula.setScale(2, RoundingMode.HALF_UP),
                totalPct, descontado, finalPagar);
    }
}
