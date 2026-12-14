package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.List;

/** Un pago de suscripción: plan, meses cubiertos y monto en dólares (precio mensual × meses, sin descuento). */
public record PagoPlan(PlanServicio plan, int meses, BigDecimal monto) {

    public static final List<Integer> MESES_VALIDOS = List.of(1, 12);

    /** Valida el plan y los meses (1 o 12). Lanza IllegalArgumentException con un mensaje apto para mostrar. */
    public static PagoPlan de(String codigoPlan, String mesesTexto) {
        PlanServicio p = CatalogoPlanes.buscar(codigoPlan).orElseThrow(() -> new IllegalArgumentException("Plan no válido."));
        int m;
        try {
            m = Integer.parseInt(mesesTexto == null ? "" : mesesTexto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Elige cuántos meses pagar (1 o 12).");
        }
        if (!MESES_VALIDOS.contains(m)) {
            throw new IllegalArgumentException("Elige cuántos meses pagar (1 o 12).");
        }
        return new PagoPlan(p, m, BigDecimal.valueOf((long) p.precioMensual() * m).setScale(2));
    }

    /** Monto con dos decimales y punto: «70.00» (formato que exige PayPal). */
    public String montoTexto() {
        return monto.setScale(2).toPlainString();
    }

    /** Texto corto y sin acentos para el recibo de PayPal. */
    public String descripcion() {
        return "SIGE plan " + plan.nombre().replace("á", "a").replace("é", "e") + " - " + meses + (meses == 1 ? " mes" : " meses");
    }
}
