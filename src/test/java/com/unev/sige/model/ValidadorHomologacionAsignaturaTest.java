package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidadorHomologacionAsignaturaTest {

    @Test
    void apruebaHomologacionConNotaYAfinidadSuficientes() {
        var sol = new ValidadorHomologacionAsignatura.SolicitudHomologacion(
                "HOM-2026-0001", "SIGE-2026-00010", "Álgebra I", "Matemática I",
                new BigDecimal("82.00"), 85);
        assertTrue(ValidadorHomologacionAsignatura.validar(sol).aprobada());
    }

    @Test
    void rechazaSiNotaEsMenorA75() {
        var sol = new ValidadorHomologacionAsignatura.SolicitudHomologacion(
                "HOM-2026-0002", "SIGE-2026-00010", "Álgebra I", "Matemática I",
                new BigDecimal("70.00"), 90);
        assertFalse(ValidadorHomologacionAsignatura.validar(sol).aprobada());
    }
}
