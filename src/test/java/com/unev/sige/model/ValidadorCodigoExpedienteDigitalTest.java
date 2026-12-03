package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorCodigoExpedienteDigitalTest {

    @Test
    void validaYNormalizaCodigoExpediente() {
        assertTrue(ValidadorCodigoExpedienteDigital.esCodigoValido("exp-2026-00012"));
        assertEquals("EXP-2026-00012", ValidadorCodigoExpedienteDigital.normalizar(" exp-2026-00012 "));
        assertFalse(ValidadorCodigoExpedienteDigital.esCodigoValido("EXP-26-12"));
    }
}
