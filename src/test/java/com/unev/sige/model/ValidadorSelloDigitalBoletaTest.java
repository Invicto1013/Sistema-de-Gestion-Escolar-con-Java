package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorSelloDigitalBoletaTest {

    @Test
    @DisplayName("Genera y valida sello digital institucional de boleta")
    void generaYValidaSello() {
        String sello = ValidadorSelloDigitalBoleta.generarSello("ab12", "cd34");
        assertEquals("SELLO-AB12-CD34", sello);
        assertTrue(ValidadorSelloDigitalBoleta.esSelloValido(sello));
        assertFalse(ValidadorSelloDigitalBoleta.esSelloValido("SELLO-12-34"));
    }
}
