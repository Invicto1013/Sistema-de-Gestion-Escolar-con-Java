package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorReconocimientoFamiliarTest {

    @Test
    void apruebaFamiliaConTresOMasActividades() {
        var nom = new ValidadorReconocimientoFamiliar.Nominacion("REC-2026-0001", "Familia Pérez", 4, true);
        assertTrue(ValidadorReconocimientoFamiliar.evaluar(nom).elegible());
    }

    @Test
    void rechazaSiTieneMenosDeTresActividades() {
        var nom = new ValidadorReconocimientoFamiliar.Nominacion("REC-2026-0002", "Familia Gómez", 2, true);
        assertFalse(ValidadorReconocimientoFamiliar.evaluar(nom).elegible());
    }
}
