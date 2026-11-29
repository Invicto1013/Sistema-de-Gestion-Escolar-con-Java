package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula las tasas de promoción, repitencia y deserción de un grado o cohorte en el SIGE.
 */
public final class CalculadorTasaPromocionGrado {

    public record ResultadoCohorte(
            int totalMatriculados,
            BigDecimal tasaPromocion,
            BigDecimal tasaRepitencia,
            BigDecimal tasaDesercion
    ) {}

    private static final BigDecimal CIEN = new BigDecimal("100.00");

    private CalculadorTasaPromocionGrado() {}

    public static ResultadoCohorte calcular(int promovidos, int repitentes, int retirados) {
        if (promovidos < 0 || repitentes < 0 || retirados < 0) {
            throw new IllegalArgumentException("Los conteos no pueden ser negativos");
        }
        int total = promovidos + repitentes + retirados;
        if (total == 0) {
            throw new IllegalArgumentException("El total de estudiantes debe ser mayor a cero");
        }
        BigDecimal div = new BigDecimal(total);
        BigDecimal pProm = new BigDecimal(promovidos).divide(div, 4, RoundingMode.HALF_UP).multiply(CIEN).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pRep = new BigDecimal(repitentes).divide(div, 4, RoundingMode.HALF_UP).multiply(CIEN).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pDes = new BigDecimal(retirados).divide(div, 4, RoundingMode.HALF_UP).multiply(CIEN).setScale(2, RoundingMode.HALF_UP);
        return new ResultadoCohorte(total, pProm, pRep, pDes);
    }
}
