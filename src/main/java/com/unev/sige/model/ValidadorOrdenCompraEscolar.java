package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Valida órdenes de compra institucionales exigiendo cotizaciones comparativas según monto en el SIGE.
 */
public final class ValidadorOrdenCompraEscolar {

    private static final BigDecimal TOPE_SIN_COTIZACIONES = new BigDecimal("15000.00");

    public record OrdenCompra(
            String codigoOrden,
            String proveedor,
            String concepto,
            BigDecimal montoTotal,
            int cantidadCotizaciones
    ) {}

    public record ResultadoValidacion(boolean aprobada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Orden de compra válida"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorOrdenCompraEscolar() {}

    public static ResultadoValidacion validar(OrdenCompra o) {
        Objects.requireNonNull(o, "La orden no puede ser nula");
        if (o.codigoOrden() == null || !o.codigoOrden().matches("^OC-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato OC-YYYY-XXXX");
        }
        if (o.proveedor() == null || o.proveedor().isBlank() || o.concepto() == null || o.concepto().isBlank()) {
            return ResultadoValidacion.rechazar("Proveedor y concepto son obligatorios");
        }
        if (o.montoTotal() == null || o.montoTotal().compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoValidacion.rechazar("El monto total debe ser positivo");
        }
        if (o.montoTotal().compareTo(TOPE_SIN_COTIZACIONES) > 0 && o.cantidadCotizaciones() < 2) {
            return ResultadoValidacion.rechazar("Compras mayores a RD$ 15,000 requieren al menos 2 cotizaciones");
        }
        return ResultadoValidacion.aprobar();
    }
}
