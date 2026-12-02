package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Controla la reposición y saldo disponible del fondo de caja chica escolar en el SIGE.
 */
public final class CalculadorFondoCajaChica {

    public record ComprobanteGasto(String numeroRecibo, String concepto, BigDecimal monto) {
        public ComprobanteGasto {
            Objects.requireNonNull(numeroRecibo);
            Objects.requireNonNull(concepto);
            if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El monto del comprobante debe ser positivo");
            }
        }
    }

    public record ResumenCaja(
            String codigoCaja,
            BigDecimal fondoAsignado,
            BigDecimal totalGastado,
            BigDecimal saldoDisponible,
            boolean requiereReposicion
    ) {}

    private static final BigDecimal UMBRAL_REPOSICION = new BigDecimal("0.30");

    private CalculadorFondoCajaChica() {}

    public static ResumenCaja calcular(String codigoCaja, BigDecimal fondoAsignado, List<ComprobanteGasto> gastos) {
        if (codigoCaja == null || !codigoCaja.startsWith("CAJA-")) {
            throw new IllegalArgumentException("El código debe iniciar con CAJA-");
        }
        Objects.requireNonNull(fondoAsignado);
        Objects.requireNonNull(gastos);
        if (fondoAsignado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El fondo asignado debe ser positivo");
        }
        BigDecimal gastado = gastos.stream()
                .map(ComprobanteGasto::monto)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        if (gastado.compareTo(fondoAsignado) > 0) {
            throw new IllegalArgumentException("El gasto total supera el fondo asignado");
        }

        BigDecimal saldo = fondoAsignado.subtract(gastado).setScale(2, RoundingMode.HALF_UP);
        BigDecimal minimo = fondoAsignado.multiply(UMBRAL_REPOSICION).setScale(2, RoundingMode.HALF_UP);
        boolean reponer = saldo.compareTo(minimo) <= 0;

        return new ResumenCaja(codigoCaja, fondoAsignado.setScale(2, RoundingMode.HALF_UP), gastado, saldo, reponer);
    }
}
