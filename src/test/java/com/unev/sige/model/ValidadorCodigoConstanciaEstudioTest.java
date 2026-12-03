package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorCodigoConstanciaEstudioTest {

    @Test
    @DisplayName("Valida código CONST-YYYY-XXXXX y genera detalle")
    void validaYGeneraDetalle() {
        assertTrue(ValidadorCodigoConstanciaEstudio.esCodigoValido("CONST-2026-00125"));
        assertFalse(ValidadorCodigoConstanciaEstudio.esCodigoValido("CONST-26-125"));
        String detalle = ValidadorCodigoConstanciaEstudio.generarDetalle(
                "CONST-2026-00125", "SIGE-2026-00045", "4to Secundaria", "2026-2027");
        assertTrue(detalle.contains("CONST-2026-00125"));
    }
}
