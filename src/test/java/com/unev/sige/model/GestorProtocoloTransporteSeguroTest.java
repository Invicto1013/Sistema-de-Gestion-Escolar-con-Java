package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GestorProtocoloTransporteSeguroTest {

    @Test
    void habilitaUnidadCuandoCumpleTodoElChecklist() {
        var chk = new GestorProtocoloTransporteSeguro.ChecklistUnidad(
                "TRN-2026-0001", "RUTA-04", true, true, true, true);
        assertTrue(GestorProtocoloTransporteSeguro.verificar(chk).habilitada());
    }

    @Test
    void rechazaSiFaltaExtintor() {
        var chk = new GestorProtocoloTransporteSeguro.ChecklistUnidad(
                "TRN-2026-0002", "RUTA-04", true, false, true, true);
        assertFalse(GestorProtocoloTransporteSeguro.verificar(chk).habilitada());
    }
}
