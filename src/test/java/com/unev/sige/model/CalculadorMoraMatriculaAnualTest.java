package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorMoraMatriculaAnualTest {

    @Test
    @DisplayName("Calcula recargo progresivo por tramos de 15 días con tope de 20%")
    void calculaMoraProgresiva() {
        var res = CalculadorMoraMatriculaAnual.calcular(new BigDecimal("10000.00"), 30);
        assertEquals(new BigDecimal("400.00"), res.recargoMora());
        assertEquals(new BigDecimal("10400.00"), res.totalAPagar());

        var tope = CalculadorMoraMatriculaAnual.calcular(new BigDecimal("10000.00"), 300);
        assertEquals(new BigDecimal("2000.00"), tope.recargoMora());
    }
}
