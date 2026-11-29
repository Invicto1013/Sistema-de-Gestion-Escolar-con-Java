package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorPresupuestoDepartamentoTest {

    @Test
    @DisplayName("Calcula ejecución presupuestaria en estado alerta preventiva")
    void calculaEjecucionYAlerta() {
        var gastos = List.of(
                new CalculadorPresupuestoDepartamento.PartidaGasto("P-01", "Reactivos", new BigDecimal("60000.00")),
                new CalculadorPresupuestoDepartamento.PartidaGasto("P-02", "Cristalería", new BigDecimal("30000.00"))
        );

        var res = CalculadorPresupuestoDepartamento.evaluar("PRES-CIENCIAS", new BigDecimal("100000.00"), gastos);
        assertEquals(new BigDecimal("90000.00"), res.ejecutado());
        assertEquals(new BigDecimal("10000.00"), res.disponible());
        assertEquals(new BigDecimal("90.00"), res.porcentajeEjecucion());
        assertEquals(CalculadorPresupuestoDepartamento.EstadoPresupuesto.ALERTA_PREVENTIVA, res.estado());
    }

    @Test
    @DisplayName("Detecta sobregiro cuando los gastos superan lo asignado")
    void detectaSobregiro() {
        var gastos = List.of(
                new CalculadorPresupuestoDepartamento.PartidaGasto("P-03", "Equipos", new BigDecimal("55000.00"))
        );
        var res = CalculadorPresupuestoDepartamento.evaluar("PRES-ARTE", new BigDecimal("50000.00"), gastos);
        assertEquals(CalculadorPresupuestoDepartamento.EstadoPresupuesto.SOBREGIRADO, res.estado());
    }
}
