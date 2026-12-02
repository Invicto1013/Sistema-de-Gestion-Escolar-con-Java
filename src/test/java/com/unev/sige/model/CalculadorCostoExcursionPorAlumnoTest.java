package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculadorCostoExcursionPorAlumnoTest {

    @Test
    void prorrateaCostoTotalEntreAlumnos() {
        var res = CalculadorCostoExcursionPorAlumno.calcular(
                25, new BigDecimal("5000.00"), new BigDecimal("200.00"), new BigDecimal("150.00"));
        assertEquals(new BigDecimal("13750.00"), res.costoTotalExcursion());
        assertEquals(new BigDecimal("550.00"), res.costoPorAlumno());
    }
}
