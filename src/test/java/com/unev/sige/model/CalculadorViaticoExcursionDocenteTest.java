package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculadorViaticoExcursionDocenteTest {

    @Test
    void calculaViaticoConBonoCoordinador() {
        var res = CalculadorViaticoExcursionDocente.calcular(3, 2, new BigDecimal("1200.00"), true);
        assertEquals(new BigDecimal("8200.00"), res.totalAsignado());
    }
}
