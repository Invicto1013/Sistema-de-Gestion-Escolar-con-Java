package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorAuditoriaExpedienteTest {

    @Test
    @DisplayName("Reporta expediente completo al 100% cuando están todos los documentos")
    void expedienteCompleto() {
        var res = ValidadorAuditoriaExpediente.auditar(
                "AUD-2026-01", EnumSet.allOf(ValidadorAuditoriaExpediente.DocumentoRequerido.class));

        assertTrue(res.completo());
        assertEquals(new BigDecimal("100.00"), res.porcentajeCumplimiento());
        assertTrue(res.faltantes().isEmpty());
    }

    @Test
    @DisplayName("Calcula porcentaje parcial y lista documentos faltantes")
    void expedienteIncompleto() {
        var entregados = Set.of(
                ValidadorAuditoriaExpediente.DocumentoRequerido.ACTA_NACIMIENTO,
                ValidadorAuditoriaExpediente.DocumentoRequerido.CERTIFICADO_SALUD,
                ValidadorAuditoriaExpediente.DocumentoRequerido.FOTO_CARNET);

        var res = ValidadorAuditoriaExpediente.auditar("AUD-2026-02", entregados);
        assertFalse(res.completo());
        assertEquals(new BigDecimal("50.00"), res.porcentajeCumplimiento());
        assertEquals(3, res.faltantes().size());
    }
}
