package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadorTasaPromocionGradoTest {

    @Test
    void calculaLasTresTasas() {
        var r = CalculadorTasaPromocionGrado.calcular(42, 5, 3);
        assertEquals(50, r.totalMatriculados());
        assertEquals(new BigDecimal("84.00"), r.tasaPromocion());
        assertEquals(new BigDecimal("10.00"), r.tasaRepitencia());
        assertEquals(new BigDecimal("6.00"), r.tasaDesercion());
    }

    @Test
    void rechazaNegativosYTotalCero() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorTasaPromocionGrado.calcular(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> CalculadorTasaPromocionGrado.calcular(0, 0, 0));
    }
}
