package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida temperaturas seguras de conservación y servicio de alimentos en el comedor escolar del SIGE.
 */
public final class ValidadorControlTemperaturaComedor {

    public enum TipoAlimento { REFRIGERADO, CALIENTE }

    public record MedicionTemperatura(
            String codigoMedicion,
            TipoAlimento tipo,
            BigDecimal temperaturaCelsius,
            String lote
    ) {}

    public record ResultadoInocuidad(boolean segura, String mensaje) {
        static ResultadoInocuidad aprobar() { return new ResultadoInocuidad(true, "Temperatura dentro de rango seguro"); }
        static ResultadoInocuidad rechazar(String razon) { return new ResultadoInocuidad(false, razon); }
    }

    private static final BigDecimal FRIO_MIN = new BigDecimal("0.00");
    private static final BigDecimal FRIO_MAX = new BigDecimal("4.00");
    private static final BigDecimal CALIENTE_MIN = new BigDecimal("60.00");

    private ValidadorControlTemperaturaComedor() {}

    public static ResultadoInocuidad verificar(MedicionTemperatura m) {
        Objects.requireNonNull(m, "La medición no puede ser nula");
        if (m.codigoMedicion() == null || !m.codigoMedicion().matches("^TEMP-\\d{4}-\\d{4}$")) {
            return ResultadoInocuidad.rechazar("El código debe tener formato TEMP-YYYY-XXXX");
        }
        if (m.tipo() == null || m.temperaturaCelsius() == null || m.lote() == null || m.lote().isBlank()) {
            return ResultadoInocuidad.rechazar("Tipo, temperatura y lote son obligatorios");
        }
        if (m.tipo() == TipoAlimento.REFRIGERADO) {
            boolean ok = m.temperaturaCelsius().compareTo(FRIO_MIN) >= 0
                    && m.temperaturaCelsius().compareTo(FRIO_MAX) <= 0;
            return ok ? ResultadoInocuidad.aprobar()
                    : ResultadoInocuidad.rechazar("Alimento refrigerado fuera de rango [0 °C, 4 °C]");
        }
        boolean ok = m.temperaturaCelsius().compareTo(CALIENTE_MIN) >= 0;
        return ok ? ResultadoInocuidad.aprobar()
                : ResultadoInocuidad.rechazar("Alimento caliente por debajo de 60 °C");
    }
}
