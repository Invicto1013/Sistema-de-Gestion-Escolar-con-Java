package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculadorPonderacionTrimestralTest {

    @Test
    void calculaNotaPonderadaYEstado() {
        var res = CalculadorPonderacionTrimestral.calcular(
                new BigDecimal("80"), new BigDecimal("90"), new BigDecimal("86"));
        assertEquals(new BigDecimal("85.60"), res.notaFinal());
        assertEquals(CalculadorPonderacionTrimestral.EstadoFinal.APROBADO, res.estado());
    }

    @Test
    void rechazaNotasFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () ->
                CalculadorPonderacionTrimestral.calcular(new BigDecimal("105"), BigDecimal.TEN, BigDecimal.TEN));
    }
}
