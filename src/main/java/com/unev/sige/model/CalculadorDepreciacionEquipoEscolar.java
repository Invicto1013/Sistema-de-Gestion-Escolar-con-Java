package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula la depreciación lineal anual y valor en libros de equipos escolares en el SIGE.
 */
public final class CalculadorDepreciacionEquipoEscolar {

    public record ResultadoDepreciacion(
            BigDecimal depreciacionAnual,
            BigDecimal depreciacionAcumulada,
            BigDecimal valorActualEnLibros
    ) {}

    private CalculadorDepreciacionEquipoEscolar() {}

    public static ResultadoDepreciacion calcular(
            BigDecimal costoInicial, BigDecimal valorResidual, int vidaUtilAnios, int aniosUso) {
        Objects.requireNonNull(costoInicial);
        Objects.requireNonNull(valorResidual);
        if (costoInicial.compareTo(BigDecimal.ZERO) <= 0 || valorResidual.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Costo inicial positivo y valor residual no negativo requeridos");
        }
        if (valorResidual.compareTo(costoInicial) >= 0) {
            throw new IllegalArgumentException("El valor residual debe ser menor al costo inicial");
        }
        if (vidaUtilAnios <= 0 || aniosUso < 0) {
            throw new IllegalArgumentException("Vida útil y años de uso inválidos");
        }

        BigDecimal baseDepreciable = costoInicial.subtract(valorResidual);
        BigDecimal anual = baseDepreciable.divide(new BigDecimal(vidaUtilAnios), 2, RoundingMode.HALF_UP);
        int aniosEfectivos = Math.min(aniosUso, vidaUtilAnios);
        BigDecimal acumulada = (aniosEfectivos == vidaUtilAnios)
                ? baseDepreciable.setScale(2, RoundingMode.HALF_UP)
                : anual.multiply(new BigDecimal(aniosEfectivos)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorLibros = costoInicial.subtract(acumulada).setScale(2, RoundingMode.HALF_UP);

        return new ResultadoDepreciacion(anual, acumulada, valorLibros);
    }
}
