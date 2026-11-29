package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorBonoPuntualidadDocenteTest {

    @Test
    @DisplayName("Otorga bono completo de 10% con asistencia perfecta")
    void otorgaBonoCompleto() {
        var reg = new CalculadorBonoPuntualidadDocente.RegistroMensualDocente(
                "DOC-101", new BigDecimal("40000.00"), 22, 22, 0, 0);

        var res = CalculadorBonoPuntualidadDocente.calcular(reg);
        assertEquals(CalculadorBonoPuntualidadDocente.NivelIncentivo.COMPLETO, res.nivel());
        assertEquals(new BigDecimal("4000.00"), res.montoBono());
    }

    @Test
    @DisplayName("Otorga bono parcial con hasta 2 tardanzas y niega si hay ausencias injustificadas")
    void otorgaParcialONiegaPorAusencia() {
        var parcial = new CalculadorBonoPuntualidadDocente.RegistroMensualDocente(
                "DOC-102", new BigDecimal("40000.00"), 22, 22, 2, 0);
        assertEquals(CalculadorBonoPuntualidadDocente.NivelIncentivo.PARCIAL,
                CalculadorBonoPuntualidadDocente.calcular(parcial).nivel());

        var sinBono = new CalculadorBonoPuntualidadDocente.RegistroMensualDocente(
                "DOC-103", new BigDecimal("40000.00"), 22, 21, 0, 1);
        assertEquals(CalculadorBonoPuntualidadDocente.NivelIncentivo.SIN_INCENTIVO,
                CalculadorBonoPuntualidadDocente.calcular(sinBono).nivel());
    }
}
