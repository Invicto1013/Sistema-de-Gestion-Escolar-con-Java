package com.unev.sige.model;

/** Fila del historial de pagos de la suscripción, ya lista para mostrar. */
public record PagoRegistro(String plan, int meses, String monto, String estado, String fecha) { }
