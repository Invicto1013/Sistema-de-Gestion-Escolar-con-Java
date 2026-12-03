package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorCodigoSolicitudTranscriptTest {

    @Test
    void validaCodigoYGeneraResumenDeTranscript() {
        assertTrue(ValidadorCodigoSolicitudTranscript.esCodigoValido("TRNS-2026-00099"));
        assertFalse(ValidadorCodigoSolicitudTranscript.esCodigoValido("TRNS-26-99"));
        String resumen = ValidadorCodigoSolicitudTranscript.generarResumen(
                "trns-2026-00099", "SIGE-2026-00010", "UNEV", true);
        assertTrue(resumen.contains("TRNS-2026-00099"));
    }
}
