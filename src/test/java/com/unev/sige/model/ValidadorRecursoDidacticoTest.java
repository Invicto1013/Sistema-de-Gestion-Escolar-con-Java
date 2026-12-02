package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorRecursoDidacticoTest {

    @Test
    void apruebaRecursoDidacticoValido() {
        var rec = new ValidadorRecursoDidactico.RecursoDigital(
                "DID-2026-0001", "Guía de ecuaciones cuadráticas",
                ValidadorRecursoDidactico.Formato.PDF, 12, true);
        assertTrue(ValidadorRecursoDidactico.validar(rec).valido());
    }

    @Test
    void rechazaArchivoMuyGrandeOSinLicencia() {
        var rec = new ValidadorRecursoDidactico.RecursoDigital(
                "DID-2026-0002", "Video largo",
                ValidadorRecursoDidactico.Formato.VIDEO, 80, false);
        assertFalse(ValidadorRecursoDidactico.validar(rec).valido());
    }
}
