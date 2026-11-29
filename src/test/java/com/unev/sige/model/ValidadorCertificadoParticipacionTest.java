package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorCertificadoParticipacionTest {

    @Test
    @DisplayName("Valida código CERT-YYYY-XXXX y genera resumen")
    void validaYGeneraResumen() {
        assertTrue(ValidadorCertificadoParticipacion.esCodigoValido("CERT-2026-0042"));
        assertFalse(ValidadorCertificadoParticipacion.esCodigoValido("CERT-26-42"));
        String resumen = ValidadorCertificadoParticipacion.generarResumen(
                "CERT-2026-0042", "Luis Gómez", "Feria de Robótica");
        assertTrue(resumen.contains("CERT-2026-0042"));
    }
}
