package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ValidadorTutoriaIndividualDocenteTest {

    @Test
    void confirmaSesionDeTutoriaValida() {
        var sesion = new ValidadorTutoriaIndividualDocente.SesionTutoria(
                "TIND-2026-0001", "DOC-12", "SIGE-2026-00015",
                LocalDate.of(2026, 12, 4), 45, "Refuerzo de álgebra");
        assertTrue(ValidadorTutoriaIndividualDocente.validar(sesion).confirmada());
    }

    @Test
    void rechazaDuracionFueraDeRango() {
        var sesion = new ValidadorTutoriaIndividualDocente.SesionTutoria(
                "TIND-2026-0002", "DOC-12", "SIGE-2026-00015",
                LocalDate.of(2026, 12, 4), 90, "Refuerzo");
        assertFalse(ValidadorTutoriaIndividualDocente.validar(sesion).confirmada());
    }
}
