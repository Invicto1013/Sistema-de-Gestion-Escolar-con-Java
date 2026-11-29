package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorDescuentoBecaFamiliarTest {

    @Test
    @DisplayName("Combina descuento de beca y hermanos respetando el tope del 80%")
    void calculaDescuentoConTope() {
        var res = CalculadorDescuentoBecaFamiliar.calcular(
                new BigDecimal("10000.00"), new BigDecimal("50.00"), 2);
        assertEquals(new BigDecimal("60.00"), res.porcentajeDescuentoTotal());
        assertEquals(new BigDecimal("6000.00"), res.montoDescontado());
        assertEquals(new BigDecimal("4000.00"), res.montoFinalPagar());

        var conTope = CalculadorDescuentoBecaFamiliar.calcular(
                new BigDecimal("10000.00"), new BigDecimal("75.00"), 3);
        assertEquals(new BigDecimal("80.00"), conTope.porcentajeDescuentoTotal());
    }
}
