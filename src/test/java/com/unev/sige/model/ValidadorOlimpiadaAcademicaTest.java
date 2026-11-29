package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorOlimpiadaAcademicaTest {

    @Test
    @DisplayName("Aprueba inscripción a olimpiada con promedio >= 85 y aval docente")
    void apruebaInscripcionValida() {
        var ins = new ValidadorOlimpiadaAcademica.InscripcionOlimpiada(
                "OLI-2026-0001", "SIGE-2026-00100",
                ValidadorOlimpiadaAcademica.AreaOlimpiada.MATEMATICA,
                new BigDecimal("91.00"), 10, true);
        assertTrue(ValidadorOlimpiadaAcademica.validar(ins).aprobada());
    }

    @Test
    @DisplayName("Rechaza inscripción con promedio insuficiente o sin aval")
    void rechazaInscripcionInvalida() {
        var bajo = new ValidadorOlimpiadaAcademica.InscripcionOlimpiada(
                "OLI-2026-0002", "SIGE-2026-00101",
                ValidadorOlimpiadaAcademica.AreaOlimpiada.FISICA,
                new BigDecimal("80.00"), 10, true);
        assertFalse(ValidadorOlimpiadaAcademica.validar(bajo).aprobada());
    }
}
