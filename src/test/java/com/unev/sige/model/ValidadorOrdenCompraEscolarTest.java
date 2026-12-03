package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidadorOrdenCompraEscolarTest {

    @Test
    void apruebaCompraMayorConDosCotizaciones() {
        var oc = new ValidadorOrdenCompraEscolar.OrdenCompra(
                "OC-2026-0001", "Suplidora Escolar", "Proyectores", new BigDecimal("22000.00"), 2);
        assertTrue(ValidadorOrdenCompraEscolar.validar(oc).aprobada());
    }

    @Test
    void rechazaCompraMayorConUnaSolaCotizacion() {
        var oc = new ValidadorOrdenCompraEscolar.OrdenCompra(
                "OC-2026-0002", "Suplidora Escolar", "Proyectores", new BigDecimal("22000.00"), 1);
        assertFalse(ValidadorOrdenCompraEscolar.validar(oc).aprobada());
    }
}
