package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorTutoriaParesTest {

    @Test
    @DisplayName("Aprueba tutoría entre pares con tutor calificado")
    void apruebaTutoriaValida() {
        var asig = new ValidadorTutoriaPares.AsignacionTutoria(
                "TUT-2026-0001", "SIGE-2026-00010", "SIGE-2026-00099",
                "Física", new BigDecimal("92.50"), 1, 2);

        assertTrue(ValidadorTutoriaPares.validar(asig).aprobada());
    }

    @Test
    @DisplayName("Rechaza si el tutor es el mismo tutorado o no alcanza índice mínimo")
    void rechazaTutoriaInvalida() {
        var mismoEstudiante = new ValidadorTutoriaPares.AsignacionTutoria(
                "TUT-2026-0002", "SIGE-2026-00010", "SIGE-2026-00010",
                "Química", new BigDecimal("95.00"), 0, 2);
        assertFalse(ValidadorTutoriaPares.validar(mismoEstudiante).aprobada());

        var indiceBajo = new ValidadorTutoriaPares.AsignacionTutoria(
                "TUT-2026-0003", "SIGE-2026-00010", "SIGE-2026-00012",
                "Química", new BigDecimal("82.00"), 0, 2);
        assertFalse(ValidadorTutoriaPares.validar(indiceBajo).aprobada());
    }
}
