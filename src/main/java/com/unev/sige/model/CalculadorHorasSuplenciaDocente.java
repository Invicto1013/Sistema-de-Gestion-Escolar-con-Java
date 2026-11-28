package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula la remuneración por horas de suplencia cubiertas por personal docente en el SIGE.
 */
public final class CalculadorHorasSuplenciaDocente {

    public record RegistroSuplencia(
            String codigoSuplencia,
            String codigoDocente,
            int horasCubiertas,
            BigDecimal tarifaPorHora,
            boolean esFinDeSemana
    ) {}

    public record ResultadoPago(BigDecimal montoBase, BigDecimal recargo, BigDecimal totalPagar) {}

    private static final BigDecimal RECARGO_FIN_SEMANA = new BigDecimal("0.25");

    private CalculadorHorasSuplenciaDocente() {}

    public static ResultadoPago calcular(RegistroSuplencia r) {
        Objects.requireNonNull(r, "El registro no puede ser nulo");
        if (r.codigoSuplencia() == null || !r.codigoSuplencia().matches("^SUP-\\d{4}-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato SUP-YYYY-XXXX");
        }
        if (r.horasCubiertas() <= 0 || r.horasCubiertas() > 40) {
            throw new IllegalArgumentException("Horas cubiertas fuera de rango [1, 40]");
        }
        if (r.tarifaPorHora() == null || r.tarifaPorHora().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La tarifa por hora debe ser positiva");
        }
        BigDecimal base = r.tarifaPorHora().multiply(new BigDecimal(r.horasCubiertas())).setScale(2, RoundingMode.HALF_UP);
        BigDecimal recargo = r.esFinDeSemana()
                ? base.multiply(RECARGO_FIN_SEMANA).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return new ResultadoPago(base, recargo, base.add(recargo).setScale(2, RoundingMode.HALF_UP));
    }
}
