package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorComitePadresCursoTest {

    @Test
    void validaDirectivaConTresIntegrantesDistintos() {
        var dir = new ValidadorComitePadresCurso.DirectivaComite(
                "CPC-2026-0001", "5to Primaria", "Ana Ruiz", "Luis Soto", "Marta Díaz");
        assertTrue(ValidadorComitePadresCurso.validar(dir).valido());
    }

    @Test
    void rechazaCargoDuplicado() {
        var dir = new ValidadorComitePadresCurso.DirectivaComite(
                "CPC-2026-0002", "5to Primaria", "Ana Ruiz", "ana ruiz", "Marta Díaz");
        assertFalse(ValidadorComitePadresCurso.validar(dir).valido());
    }
}
