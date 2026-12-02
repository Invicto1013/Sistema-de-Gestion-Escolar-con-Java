package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidadorControlTemperaturaComedorTest {

    @Test
    void validaRangosSegurosFrioYCaliente() {
        var frio = new ValidadorControlTemperaturaComedor.MedicionTemperatura(
                "TEMP-2026-0001", ValidadorControlTemperaturaComedor.TipoAlimento.REFRIGERADO,
                new BigDecimal("3.00"), "LOTE-A");
        assertTrue(ValidadorControlTemperaturaComedor.verificar(frio).segura());

        var calienteRiesgo = new ValidadorControlTemperaturaComedor.MedicionTemperatura(
                "TEMP-2026-0002", ValidadorControlTemperaturaComedor.TipoAlimento.CALIENTE,
                new BigDecimal("48.00"), "LOTE-B");
        assertFalse(ValidadorControlTemperaturaComedor.verificar(calienteRiesgo).segura());
    }
}
