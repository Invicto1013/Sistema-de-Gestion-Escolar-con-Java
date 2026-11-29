package com.unev.sige.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida pólizas de seguro escolar contra accidentes estudiantiles en el SIGE.
 */
public final class ValidadorSeguroEscolar {

    public enum Cobertura { BASICA, INTERMEDIA, INTEGRAL }

    public record PolizaSeguro(
            String codigoPoliza,
            String cueEstudiante,
            Cobertura cobertura,
            LocalDate fechaInicio,
            LocalDate fechaVencimiento,
            BigDecimal montoCobertura
    ) {}

    public record ResultadoValidacion(boolean vigente, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Póliza de seguro escolar vigente"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private static final BigDecimal COBERTURA_MINIMA = new BigDecimal("50000.00");

    private ValidadorSeguroEscolar() {}

    public static ResultadoValidacion validar(PolizaSeguro p, LocalDate fechaReferencia) {
        Objects.requireNonNull(p, "La póliza no puede ser nula");
        Objects.requireNonNull(fechaReferencia, "La fecha de referencia es obligatoria");

        if (p.codigoPoliza() == null || !p.codigoPoliza().matches("^SEG-\\d{4}-\\d{5}$")) {
            return ResultadoValidacion.rechazar("El código de póliza debe tener formato SEG-YYYY-XXXXX");
        }
        if (p.cueEstudiante() == null || !p.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("El CUE del estudiante es inválido");
        }
        if (p.cobertura() == null) {
            return ResultadoValidacion.rechazar("El tipo de cobertura es obligatorio");
        }
        if (p.fechaInicio() == null || p.fechaVencimiento() == null
                || !p.fechaVencimiento().isAfter(p.fechaInicio())) {
            return ResultadoValidacion.rechazar("Rango de vigencia inválido");
        }
        if (fechaReferencia.isBefore(p.fechaInicio()) || fechaReferencia.isAfter(p.fechaVencimiento())) {
            return ResultadoValidacion.rechazar("La póliza no está vigente en la fecha consultada");
        }
        if (p.montoCobertura() == null || p.montoCobertura().compareTo(COBERTURA_MINIMA) < 0) {
            return ResultadoValidacion.rechazar("La cobertura mínima debe ser de " + COBERTURA_MINIMA);
        }
        return ResultadoValidacion.aprobar();
    }
}
