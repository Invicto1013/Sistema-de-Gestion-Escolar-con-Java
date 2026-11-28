package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorIndiceDisciplinarioTest {

    @Test
    @DisplayName("Calcula índice disciplinario con tope de 100 y estatus ejemplar")
    void calculaIndiceEjemplar() {
        var reg = new CalculadorIndiceDisciplinario.RegistroDisciplinario(3, 1, 0, 0);
        var res = CalculadorIndiceDisciplinario.calcular(reg);

        assertEquals(new BigDecimal("100.00"), res.puntaje());
        assertEquals(CalculadorIndiceDisciplinario.EstatusConvivencia.EJEMPLAR, res.estatus());
    }

    @Test
    @DisplayName("Aplica descuentos por faltas graves y suspensiones y asigna estatus crítico")
    void calculaIndiceCritico() {
        var reg = new CalculadorIndiceDisciplinario.RegistroDisciplinario(0, 2, 2, 1);
        var res = CalculadorIndiceDisciplinario.calcular(reg);

        assertEquals(new BigDecimal("50.00"), res.puntaje());
        assertEquals(CalculadorIndiceDisciplinario.EstatusConvivencia.CRITICO, res.estatus());
    }
}
