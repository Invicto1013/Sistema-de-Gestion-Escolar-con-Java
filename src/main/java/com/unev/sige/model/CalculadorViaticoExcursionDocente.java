package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula los viáticos institucionales asignados a docentes acompañantes en excursiones escolares del SIGE.
 */
public final class CalculadorViaticoExcursionDocente {

    public record ResultadoViatico(
            int docentes,
            int dias,
            BigDecimal totalAsignado
    ) {}

    private static final BigDecimal BONO_COORDINADOR = new BigDecimal("500.00");

    private CalculadorViaticoExcursionDocente() {}

    public static ResultadoViatico calcular(int docentes, int dias, BigDecimal tarifaDiaria, boolean incluyeCoordinador) {
        Objects.requireNonNull(tarifaDiaria);
        if (docentes <= 0 || dias <= 0 || tarifaDiaria.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Docentes, días y tarifa diaria deben ser positivos");
        }
        BigDecimal total = tarifaDiaria
                .multiply(new BigDecimal(docentes))
                .multiply(new BigDecimal(dias));
        if (incluyeCoordinador) {
            total = total.add(BONO_COORDINADOR.multiply(new BigDecimal(dias)));
        }
        return new ResultadoViatico(docentes, dias, total.setScale(2, RoundingMode.HALF_UP));
    }
}
