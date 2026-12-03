package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculadorAntiguedadDocenteTest {

    @Test
    void calculaBonificacionPorTramosDeTresAniosConTope() {
        var res = CalculadorAntiguedadDocente.calcular(2016, 2026, new BigDecimal("40000.00"));
        assertEquals(10, res.aniosServicio());
        assertEquals(new BigDecimal("15.00"), res.porcentajeBonificacion());
        assertEquals(new BigDecimal("6000.00"), res.montoBonificacion());
    }
}
