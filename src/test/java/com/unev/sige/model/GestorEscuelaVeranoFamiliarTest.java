package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GestorEscuelaVeranoFamiliarTest {

    @Test
    void confirmaInscripcionDeVeranoValida() {
        var ins = new GestorEscuelaVeranoFamiliar.InscripcionVerano(
                "VER-2026-0001", "SIGE-2026-00055",
                GestorEscuelaVeranoFamiliar.Taller.HUERTO_FAMILIAR, 3, true);
        assertTrue(GestorEscuelaVeranoFamiliar.validar(ins).confirmada());
    }

    @Test
    void rechazaSinCompromiso() {
        var ins = new GestorEscuelaVeranoFamiliar.InscripcionVerano(
                "VER-2026-0002", "SIGE-2026-00055",
                GestorEscuelaVeranoFamiliar.Taller.DEPORTES, 2, false);
        assertFalse(GestorEscuelaVeranoFamiliar.validar(ins).confirmada());
    }
}
