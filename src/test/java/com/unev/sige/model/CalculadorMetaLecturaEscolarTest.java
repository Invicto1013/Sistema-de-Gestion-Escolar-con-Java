package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadorMetaLecturaEscolarTest {

    @Test
    @DisplayName("Calcula porcentaje de avance y nivel lector")
    void calculaMetaLectura() {
        var cumplido = CalculadorMetaLecturaEscolar.calcular(12, 10);
        assertEquals(new BigDecimal("100.00"), cumplido.porcentajeAvance());
        assertEquals(CalculadorMetaLecturaEscolar.NivelLector.META_CUMPLIDA, cumplido.nivel());

        var progreso = CalculadorMetaLecturaEscolar.calcular(4, 10);
        assertEquals(new BigDecimal("40.00"), progreso.porcentajeAvance());
        assertEquals(CalculadorMetaLecturaEscolar.NivelLector.EN_PROGRESO, progreso.nivel());
    }
}
