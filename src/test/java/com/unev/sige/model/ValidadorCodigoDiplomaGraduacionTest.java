package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorCodigoDiplomaGraduacionTest {

    @Test
    void validaCodigoYEmiteReferencia() {
        assertTrue(ValidadorCodigoDiplomaGraduacion.esCodigoValido("DIP-2026-00321"));
        assertFalse(ValidadorCodigoDiplomaGraduacion.esCodigoValido("DIP-2026-12"));
        String ref = ValidadorCodigoDiplomaGraduacion.emitirReferencia("dip-2026-00321", "SIGE-2026-00010", "2026");
        assertTrue(ref.contains("DIP-2026-00321"));
    }
}
