package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorPromedioGrupalTest {

    @Test
    @DisplayName("Calcula promedio, mediana, aprobados y distribución por rango")
    void calculaEstadisticasGrupales() {
        List<BigDecimal> notas = List.of(
                new BigDecimal("55"), new BigDecimal("70"),
                new BigDecimal("85"), new BigDecimal("95"));

        var stats = CalculadorPromedioGrupal.calcular(notas);
        assertEquals(new BigDecimal("76.25"), stats.promedio());
        assertEquals(new BigDecimal("77.50"), stats.mediana());
        assertEquals(new BigDecimal("95"), stats.notaMaxima());
        assertEquals(new BigDecimal("55"), stats.notaMinima());
        assertEquals(3, stats.aprobados());
        assertEquals(1, stats.reprobados());
        assertEquals(new BigDecimal("75.00"), stats.tasaAprobacion());

        Map<String, Long> dist = CalculadorPromedioGrupal.distribucionPorRango(notas);
        assertEquals(1L, dist.get("0-59"));
        assertEquals(1L, dist.get("90-100"));
    }

    @Test
    @DisplayName("Rechaza listas vacías o notas fuera de rango")
    void rechazaListaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorPromedioGrupal.calcular(List.of()));
        assertThrows(IllegalArgumentException.class, () ->
                CalculadorPromedioGrupal.calcular(List.of(new BigDecimal("105"))));
    }
}
