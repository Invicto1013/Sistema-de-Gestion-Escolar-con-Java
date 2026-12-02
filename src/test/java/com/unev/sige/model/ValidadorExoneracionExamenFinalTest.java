package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidadorExoneracionExamenFinalTest {

    @Test
    void apruebaExoneracionConExcelenciaYAsistencia() {
        var sol = new ValidadorExoneracionExamenFinal.SolicitudExoneracion(
                "EXO-2026-0001", "SIGE-2026-00020",
                new BigDecimal("94.00"), new BigDecimal("97.00"), 0);
        assertTrue(ValidadorExoneracionExamenFinal.evaluar(sol).exonerado());
    }

    @Test
    void rechazaSiTieneFaltaGrave() {
        var sol = new ValidadorExoneracionExamenFinal.SolicitudExoneracion(
                "EXO-2026-0002", "SIGE-2026-00020",
                new BigDecimal("95.00"), new BigDecimal("98.00"), 1);
        assertFalse(ValidadorExoneracionExamenFinal.evaluar(sol).exonerado());
    }
}
