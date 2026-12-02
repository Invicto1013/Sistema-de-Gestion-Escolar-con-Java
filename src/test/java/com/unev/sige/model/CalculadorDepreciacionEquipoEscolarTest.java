package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculadorDepreciacionEquipoEscolarTest {

    @Test
    void calculaDepreciacionLinealYValorEnLibros() {
        var res = CalculadorDepreciacionEquipoEscolar.calcular(
                new BigDecimal("50000.00"), new BigDecimal("5000.00"), 5, 2);
        assertEquals(new BigDecimal("9000.00"), res.depreciacionAnual());
        assertEquals(new BigDecimal("18000.00"), res.depreciacionAcumulada());
        assertEquals(new BigDecimal("32000.00"), res.valorActualEnLibros());
    }
}
