package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorAsistenciaDocenteTest {

    @Test
    @DisplayName("Calcula asistencia docente óptima y en alerta")
    void calculaAsistencia() {
        var optima = CalculadorAsistenciaDocente.calcular(20, 20);
        assertEquals(new BigDecimal("100.00"), optima.porcentajeAsistencia());
        assertEquals(CalculadorAsistenciaDocente.EstadoAsistencia.OPTIMA, optima.estado());

        var alerta = CalculadorAsistenciaDocente.calcular(20, 15);
        assertEquals(new BigDecimal("75.00"), alerta.porcentajeAsistencia());
        assertEquals(CalculadorAsistenciaDocente.EstadoAsistencia.ALERTA, alerta.estado());
    }
}
