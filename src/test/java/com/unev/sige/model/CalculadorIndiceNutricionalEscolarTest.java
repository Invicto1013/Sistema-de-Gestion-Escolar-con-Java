package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadorIndiceNutricionalEscolarTest {

    @Test
    void clasificaPorImc() {
        assertEquals(CalculadorIndiceNutricionalEscolar.CategoriaReferencial.BAJO_PESO,
                CalculadorIndiceNutricionalEscolar.calcular(new BigDecimal("30"), new BigDecimal("1.50")).categoria());
        var normal = CalculadorIndiceNutricionalEscolar.calcular(new BigDecimal("45.5"), new BigDecimal("1.52"));
        assertEquals(CalculadorIndiceNutricionalEscolar.CategoriaReferencial.NORMAL, normal.categoria());
        assertEquals(new BigDecimal("19.69"), normal.imc());
        assertEquals(CalculadorIndiceNutricionalEscolar.CategoriaReferencial.SOBREPESO,
                CalculadorIndiceNutricionalEscolar.calcular(new BigDecimal("65"), new BigDecimal("1.55")).categoria());
        assertEquals(CalculadorIndiceNutricionalEscolar.CategoriaReferencial.ATENCION_MEDICA,
                CalculadorIndiceNutricionalEscolar.calcular(new BigDecimal("90"), new BigDecimal("1.55")).categoria());
    }

    @Test
    void rechazaValoresNoPositivos() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorIndiceNutricionalEscolar.calcular(BigDecimal.ZERO, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> CalculadorIndiceNutricionalEscolar.calcular(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(NullPointerException.class, () -> CalculadorIndiceNutricionalEscolar.calcular(null, BigDecimal.ONE));
    }
}
