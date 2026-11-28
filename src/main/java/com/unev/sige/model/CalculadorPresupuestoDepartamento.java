package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Calcula la ejecución presupuestaria y alertas de sobregiro por departamento académico en el SIGE.
 */
public final class CalculadorPresupuestoDepartamento {

    public enum EstadoPresupuesto { NORMAL, ALERTA_PREVENTIVA, SOBREGIRADO }

    public record PartidaGasto(String codigoPartida, String concepto, BigDecimal monto) {
        public PartidaGasto {
            Objects.requireNonNull(codigoPartida);
            Objects.requireNonNull(concepto);
            if (monto == null || monto.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("El monto de la partida no puede ser negativo");
            }
        }
    }

    public record ResumenPresupuesto(
            String codigoPresupuesto,
            BigDecimal asignado,
            BigDecimal ejecutado,
            BigDecimal disponible,
            BigDecimal porcentajeEjecucion,
            EstadoPresupuesto estado
    ) {}

    private static final BigDecimal UMBRAL_ALERTA = new BigDecimal("85.00");
    private static final BigDecimal CIEN = new BigDecimal("100.00");

    private CalculadorPresupuestoDepartamento() {}

    public static ResumenPresupuesto evaluar(String codigoPresupuesto, BigDecimal asignado, List<PartidaGasto> gastos) {
        if (codigoPresupuesto == null || !codigoPresupuesto.startsWith("PRES-")) {
            throw new IllegalArgumentException("El código de presupuesto debe iniciar con PRES-");
        }
        Objects.requireNonNull(asignado);
        Objects.requireNonNull(gastos);
        if (asignado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto asignado debe ser positivo");
        }

        BigDecimal ejecutado = gastos.stream()
                .map(PartidaGasto::monto)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal disponible = asignado.subtract(ejecutado).setScale(2, RoundingMode.HALF_UP);
        BigDecimal porcentaje = ejecutado.divide(asignado, 4, RoundingMode.HALF_UP)
                .multiply(CIEN)
                .setScale(2, RoundingMode.HALF_UP);

        EstadoPresupuesto estado;
        if (porcentaje.compareTo(CIEN) > 0) {
            estado = EstadoPresupuesto.SOBREGIRADO;
        } else if (porcentaje.compareTo(UMBRAL_ALERTA) >= 0) {
            estado = EstadoPresupuesto.ALERTA_PREVENTIVA;
        } else {
            estado = EstadoPresupuesto.NORMAL;
        }

        return new ResumenPresupuesto(
                codigoPresupuesto, asignado.setScale(2, RoundingMode.HALF_UP),
                ejecutado, disponible, porcentaje, estado);
    }
}
