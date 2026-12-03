package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculadorEvaluacionParesDocenteTest {

    @Test
    void calculaPromedioYNivelDestacado() {
        var res = CalculadorEvaluacionParesDocente.calcular(5, 4, 5, 4);
        assertEquals(new BigDecimal("4.50"), res.promedio());
        assertEquals(CalculadorEvaluacionParesDocente.NivelDesempeno.DESTACADO, res.nivel());
    }

    @Test
    void rechazaCriterioFueraDeEscala() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorEvaluacionParesDocente.calcular(6, 4, 4, 4));
    }
}
