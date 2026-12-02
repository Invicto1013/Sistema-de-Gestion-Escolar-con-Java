package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorAlergiaMedicamentoTest {

    @Test
    void registraAlertaMedicaValida() {
        var ficha = new ValidadorAlergiaMedicamento.FichaAlergia(
                "MED-2026-0001", "SIGE-2026-00030", "Penicilina",
                ValidadorAlergiaMedicamento.GravedadReaccion.ANAFILACTICA, "809-555-1234", true);
        assertTrue(ValidadorAlergiaMedicamento.validar(ficha).registrada());
    }

    @Test
    void rechazaSinValidacionDeTutor() {
        var ficha = new ValidadorAlergiaMedicamento.FichaAlergia(
                "MED-2026-0002", "SIGE-2026-00030", "Ibuprofeno",
                ValidadorAlergiaMedicamento.GravedadReaccion.LEVE, "809-555-1234", false);
        assertFalse(ValidadorAlergiaMedicamento.validar(ficha).registrada());
    }
}
