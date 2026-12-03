package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadorPromedioPonderadoCreditosTest {

    @Test
    void calculaPromedioPonderadoYNivel() {
        var materias = List.of(
                new CalculadorPromedioPonderadoCreditos.MateriaConCredito(new BigDecimal("95"), 4),
                new CalculadorPromedioPonderadoCreditos.MateriaConCredito(new BigDecimal("85"), 2)
        );
        var res = CalculadorPromedioPonderadoCreditos.calcular(materias);
        assertEquals(6, res.totalCreditos());
        assertEquals(new BigDecimal("91.67"), res.promedioPonderado());
        assertEquals(CalculadorPromedioPonderadoCreditos.NivelRendimiento.SOBRESALIENTE, res.nivel());
    }
}
