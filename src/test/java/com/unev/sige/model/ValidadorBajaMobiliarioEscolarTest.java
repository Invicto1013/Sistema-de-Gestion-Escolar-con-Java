package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorBajaMobiliarioEscolarTest {

    @Test
    void apruebaActaDeBajaConDictamenYAprobacion() {
        var acta = new ValidadorBajaMobiliarioEscolar.ActaBaja(
                "BAJA-2026-0001", "INV-001",
                ValidadorBajaMobiliarioEscolar.MotivoBaja.DETERIORO_IRREPARABLE,
                "Estructura metálica fracturada sin reparación", true);
        assertTrue(ValidadorBajaMobiliarioEscolar.validar(acta).procedente());
    }

    @Test
    void rechazaSinAprobacionDeDireccion() {
        var acta = new ValidadorBajaMobiliarioEscolar.ActaBaja(
                "BAJA-2026-0002", "INV-002",
                ValidadorBajaMobiliarioEscolar.MotivoBaja.OBSOLESCENCIA,
                "Equipo obsoleto fuera de soporte técnico", false);
        assertFalse(ValidadorBajaMobiliarioEscolar.validar(acta).procedente());
    }
}
