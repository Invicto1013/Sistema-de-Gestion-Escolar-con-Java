package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorCreditosAcademicosTest {

    @Test
    @DisplayName("Calcula créditos aprobados, pendientes y promedio ponderado")
    void calculaCreditosYPromedio() {
        var asignaturas = List.of(
                new CalculadorCreditosAcademicos.AsignaturaCursada("MAT-101", "Matemática I", 4, new BigDecimal("90")),
                new CalculadorCreditosAcademicos.AsignaturaCursada("LEN-101", "Lengua I", 3, new BigDecimal("60"))
        );

        var resumen = CalculadorCreditosAcademicos.calcular(asignaturas);
        assertEquals(4, resumen.creditosAprobados());
        assertEquals(176, resumen.creditosPendientes());
        assertEquals(new BigDecimal("77.14"), resumen.promedioAcumulado());
        assertFalse(resumen.eligibleGraduacion());
    }

    @Test
    @DisplayName("Rechaza asignaturas con créditos o notas fuera de rango")
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () ->
                new CalculadorCreditosAcademicos.AsignaturaCursada("FIS-101", "Física", 12, new BigDecimal("85")));
        assertThrows(IllegalArgumentException.class, () ->
                new CalculadorCreditosAcademicos.AsignaturaCursada("FIS-101", "Física", 4, new BigDecimal("105")));
    }
}
