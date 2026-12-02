package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GestorClubLecturaEscolarTest {

    @Test
    void agregaMiembrosYRespetaCupoMaximo() {
        var club = new GestorClubLecturaEscolar("CLB-2026-0001", "Cien años de soledad");
        assertTrue(club.agregarMiembro("SIGE-2026-00001"));
        assertFalse(club.agregarMiembro("SIGE-2026-00001"));
        assertEquals(24, club.cuposDisponibles());
    }
}
