package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadorIndiceAsistenciaSemestralTest {

    @Test
    void dosTardanzasEquivalenAUnaFalta() {
        var r = CalculadorIndiceAsistenciaSemestral.calcular(100, 4, 6);
        assertEquals(new BigDecimal("7.00"), r.faltasEquivalentes());
        assertEquals(new BigDecimal("93.00"), r.porcentajeEfectivo());
        assertEquals(CalculadorIndiceAsistenciaSemestral.CondicionAsistencia.EXCELENTE, r.condicion());
    }

    @Test
    void clasificaRegularYRiesgo() {
        assertEquals(CalculadorIndiceAsistenciaSemestral.CondicionAsistencia.REGULAR,
                CalculadorIndiceAsistenciaSemestral.calcular(100, 15, 0).condicion());
        assertEquals(CalculadorIndiceAsistenciaSemestral.CondicionAsistencia.RIESGO,
                CalculadorIndiceAsistenciaSemestral.calcular(100, 30, 0).condicion());
    }

    @Test
    void rechazaConteosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorIndiceAsistenciaSemestral.calcular(0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadorIndiceAsistenciaSemestral.calcular(10, 11, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadorIndiceAsistenciaSemestral.calcular(10, 0, -1));
    }
}
