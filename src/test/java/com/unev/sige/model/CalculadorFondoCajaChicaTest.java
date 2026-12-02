package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorFondoCajaChicaTest {

    @Test
    @DisplayName("Calcula saldo disponible y detecta necesidad de reposición")
    void calculaCajaChica() {
        var gastos = List.of(
                new CalculadorFondoCajaChica.ComprobanteGasto("REC-01", "Papelería", new BigDecimal("4500.00")),
                new CalculadorFondoCajaChica.ComprobanteGasto("REC-02", "Agua y café", new BigDecimal("3500.00"))
        );
        var res = CalculadorFondoCajaChica.calcular("CAJA-DIR", new BigDecimal("10000.00"), gastos);
        assertEquals(new BigDecimal("8000.00"), res.totalGastado());
        assertEquals(new BigDecimal("2000.00"), res.saldoDisponible());
        assertTrue(res.requiereReposicion());
    }
}
