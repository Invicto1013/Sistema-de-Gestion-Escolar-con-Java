package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula incentivos institucionales por puntualidad y asistencia perfecta del personal docente en el SIGE.
 */
public final class CalculadorBonoPuntualidadDocente {

    public enum NivelIncentivo { COMPLETO, PARCIAL, SIN_INCENTIVO }

    public record RegistroMensualDocente(
            String codigoDocente,
            BigDecimal salarioBase,
            int diasLaborables,
            int diasAsistidos,
            int tardanzas,
            int ausenciasInjustificadas
    ) {}

    public record ResultadoBono(
            BigDecimal porcentajeAplicado,
            BigDecimal montoBono,
            NivelIncentivo nivel
    ) {}

    private static final BigDecimal PCT_COMPLETO = new BigDecimal("0.10");
    private static final BigDecimal PCT_PARCIAL = new BigDecimal("0.05");

    private CalculadorBonoPuntualidadDocente() {}

    public static ResultadoBono calcular(RegistroMensualDocente r) {
        Objects.requireNonNull(r, "El registro no puede ser nulo");
        if (r.salarioBase() == null || r.salarioBase().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Salario base inválido");
        }
        if (r.diasLaborables() <= 0 || r.diasAsistidos() < 0 || r.diasAsistidos() > r.diasLaborables()) {
            throw new IllegalArgumentException("Días asistidos fuera de rango");
        }
        if (r.tardanzas() < 0 || r.ausenciasInjustificadas() < 0) {
            throw new IllegalArgumentException("Tardanzas o ausencias no pueden ser negativas");
        }

        if (r.ausenciasInjustificadas() == 0 && r.tardanzas() == 0 && r.diasAsistidos() == r.diasLaborables()) {
            BigDecimal bono = r.salarioBase().multiply(PCT_COMPLETO).setScale(2, RoundingMode.HALF_UP);
            return new ResultadoBono(new BigDecimal("10.00"), bono, NivelIncentivo.COMPLETO);
        }
        if (r.ausenciasInjustificadas() == 0 && r.tardanzas() <= 2) {
            BigDecimal bono = r.salarioBase().multiply(PCT_PARCIAL).setScale(2, RoundingMode.HALF_UP);
            return new ResultadoBono(new BigDecimal("5.00"), bono, NivelIncentivo.PARCIAL);
        }
        return new ResultadoBono(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), NivelIncentivo.SIN_INCENTIVO);
    }
}
