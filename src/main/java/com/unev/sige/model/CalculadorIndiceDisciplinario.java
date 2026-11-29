package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el índice disciplinario semestral del estudiante en base a 100 puntos
 * con descuentos por amonestaciones y bonificaciones por mérito cívico en el SIGE.
 */
public final class CalculadorIndiceDisciplinario {

    public enum EstatusConvivencia { EJEMPLAR, SATISFACTORIO, OBSERVACION, CRITICO }

    public record RegistroDisciplinario(
            int meritosCivicos,
            int amonestacionesLeves,
            int faltasGraves,
            int suspensiones
    ) {}

    public record ResultadoIndice(BigDecimal puntaje, EstatusConvivencia estatus) {}

    private static final BigDecimal BASE = new BigDecimal("100.00");
    private static final BigDecimal PUNTOS_MERITO = new BigDecimal("2.50");
    private static final BigDecimal PUNTOS_LEVE = new BigDecimal("3.00");
    private static final BigDecimal PUNTOS_GRAVE = new BigDecimal("12.00");
    private static final BigDecimal PUNTOS_SUSPENSION = new BigDecimal("20.00");

    private CalculadorIndiceDisciplinario() {}

    public static ResultadoIndice calcular(RegistroDisciplinario r) {
        Objects.requireNonNull(r, "El registro no puede ser nulo");
        if (r.meritosCivicos() < 0 || r.amonestacionesLeves() < 0
                || r.faltasGraves() < 0 || r.suspensiones() < 0) {
            throw new IllegalArgumentException("Los conteos no pueden ser negativos");
        }

        BigDecimal bono = PUNTOS_MERITO.multiply(new BigDecimal(r.meritosCivicos()));
        BigDecimal descuento = PUNTOS_LEVE.multiply(new BigDecimal(r.amonestacionesLeves()))
                .add(PUNTOS_GRAVE.multiply(new BigDecimal(r.faltasGraves())))
                .add(PUNTOS_SUSPENSION.multiply(new BigDecimal(r.suspensiones())));

        BigDecimal puntaje = BASE.add(bono).subtract(descuento).setScale(2, RoundingMode.HALF_UP);
        if (puntaje.compareTo(BASE) > 0) puntaje = BASE;
        if (puntaje.compareTo(BigDecimal.ZERO) < 0) puntaje = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        EstatusConvivencia estatus;
        if (puntaje.compareTo(new BigDecimal("90.00")) >= 0) estatus = EstatusConvivencia.EJEMPLAR;
        else if (puntaje.compareTo(new BigDecimal("75.00")) >= 0) estatus = EstatusConvivencia.SATISFACTORIO;
        else if (puntaje.compareTo(new BigDecimal("60.00")) >= 0) estatus = EstatusConvivencia.OBSERVACION;
        else estatus = EstatusConvivencia.CRITICO;

        return new ResultadoIndice(puntaje, estatus);
    }
}
