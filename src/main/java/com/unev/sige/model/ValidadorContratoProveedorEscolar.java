package com.unev.sige.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida vigencia y condiciones de contratos con proveedores de servicios escolares en el SIGE.
 */
public final class ValidadorContratoProveedorEscolar {

    public enum ServicioContratado { CAFETERIA, LIMPIEZA, SEGURIDAD, TRANSPORTE, MANTENIMIENTO }

    public record ContratoProveedor(
            String codigoContrato,
            String nombreProveedor,
            ServicioContratado servicio,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            BigDecimal montoMensual
    ) {}

    public record ResultadoValidacion(boolean vigente, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Contrato de proveedor vigente"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorContratoProveedorEscolar() {}

    public static ResultadoValidacion validar(ContratoProveedor c, LocalDate fechaReferencia) {
        Objects.requireNonNull(c, "El contrato no puede ser nulo");
        Objects.requireNonNull(fechaReferencia, "La fecha de referencia es obligatoria");
        if (c.codigoContrato() == null || !c.codigoContrato().matches("^PROV-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato PROV-YYYY-XXXX");
        }
        if (c.nombreProveedor() == null || c.nombreProveedor().isBlank() || c.servicio() == null) {
            return ResultadoValidacion.rechazar("Proveedor y tipo de servicio son obligatorios");
        }
        if (c.fechaInicio() == null || c.fechaFin() == null || !c.fechaFin().isAfter(c.fechaInicio())) {
            return ResultadoValidacion.rechazar("Rango de fechas del contrato inválido");
        }
        if (fechaReferencia.isBefore(c.fechaInicio()) || fechaReferencia.isAfter(c.fechaFin())) {
            return ResultadoValidacion.rechazar("El contrato no está vigente en la fecha consultada");
        }
        if (c.montoMensual() == null || c.montoMensual().compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoValidacion.rechazar("El monto mensual debe ser positivo");
        }
        return ResultadoValidacion.aprobar();
    }
}
