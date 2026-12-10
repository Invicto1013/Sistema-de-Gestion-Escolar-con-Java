package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CentroEducativoTest {

    @Test
    void normalizaCodigoYNombre() {
        CentroEducativo c = CentroEducativo.nuevo(" lic 001 ", "  Liceo   Juan Pablo Duarte ", "liceo", " Santiago ", "", "809-555-0100");
        assertEquals("LIC-001", c.codigo());
        assertEquals("Liceo Juan Pablo Duarte", c.nombre());
        assertEquals(TipoCentro.LICEO, c.tipo());
        assertEquals("Santiago", c.provincia());
        assertNull(c.direccion());
        assertTrue(c.activo());
        assertFalse(c.esPrincipal());
    }

    @Test
    void aceptaTipoConTildeYEtiqueta() {
        assertEquals(TipoCentro.POLITECNICO, TipoCentro.desde("Politécnico"));
        assertEquals(TipoCentro.ESCUELA, TipoCentro.desde("ESCUELA"));
        assertThrows(IllegalArgumentException.class, () -> TipoCentro.desde("universidad"));
        assertThrows(IllegalArgumentException.class, () -> TipoCentro.desde(null));
    }

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("", "Liceo X", "LICEO", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("A", "Liceo X", "LICEO", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("L<1>", "Liceo X", "LICEO", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("L1", "ab", "LICEO", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("L1", "x".repeat(121), "LICEO", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("L1", "Liceo X", "LICEO", "p".repeat(61), null, null));
        assertThrows(IllegalArgumentException.class, () -> CentroEducativo.nuevo("L1", "Liceo X", "LICEO", null, null, "abc"));
    }

    @Test
    void soloAdminYDirectorGestionan() {
        assertTrue(CentroEducativo.puedeGestionar(Rol.ADMIN));
        assertTrue(CentroEducativo.puedeGestionar(Rol.DIRECTOR));
        for (Rol r : new Rol[] {Rol.PROFESOR, Rol.ESTUDIANTE, Rol.PADRE, Rol.SECRETARIA}) assertFalse(CentroEducativo.puedeGestionar(r));
        assertFalse(CentroEducativo.puedeGestionar(null));
    }

    @Test
    void elResumenSumaLosGrupos() {
        assertEquals(10, new ResumenCentro(null, 1, 2, 3, 4).total());
    }
}
