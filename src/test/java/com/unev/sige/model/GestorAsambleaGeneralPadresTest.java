package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorAsambleaGeneralPadresTest {

    @Test
    @DisplayName("Aprueba moción cuando hay quórum >= 50% y mayoría a favor")
    void apruebaMocionConQuorum() {
        var reg = new GestorAsambleaGeneralPadres.RegistroAsamblea("ASAM-2026-0001", 100, 60, 45, 10);
        var res = GestorAsambleaGeneralPadres.evaluar(reg);
        assertTrue(res.quorumValido());
        assertTrue(res.mocionAprobada());
        assertEquals(new BigDecimal("60.00"), res.porcentajeAsistencia());
    }

    @Test
    @DisplayName("No aprueba moción si no alcanza el quórum mínimo")
    void rechazaSinQuorum() {
        var reg = new GestorAsambleaGeneralPadres.RegistroAsamblea("ASAM-2026-0002", 100, 40, 35, 5);
        var res = GestorAsambleaGeneralPadres.evaluar(reg);
        assertFalse(res.quorumValido());
        assertFalse(res.mocionAprobada());
    }
}
