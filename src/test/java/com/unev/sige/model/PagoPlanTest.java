package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PagoPlanTest {

    @Test
    void calculaElMontoPorMeses() {
        assertEquals("70.00", PagoPlan.de("ESTANDAR", "1").montoTexto());
        assertEquals("840.00", PagoPlan.de("estandar", "12").montoTexto());
        assertEquals("30.00", PagoPlan.de("ESENCIAL", " 1 ").montoTexto());
    }

    @Test
    void rechazaPlanOMesesInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> PagoPlan.de("NOEXISTE", "1"));
        assertThrows(IllegalArgumentException.class, () -> PagoPlan.de("ESTANDAR", "3"));
        assertThrows(IllegalArgumentException.class, () -> PagoPlan.de("ESTANDAR", "abc"));
        assertThrows(IllegalArgumentException.class, () -> PagoPlan.de("ESTANDAR", null));
    }

    @Test
    void laDescripcionNoLlevaAcentos() {
        assertEquals("SIGE plan Estandar - 12 meses", PagoPlan.de("ESTANDAR", "12").descripcion());
        assertEquals("SIGE plan Esencial - 1 mes", PagoPlan.de("ESENCIAL", "1").descripcion());
    }
}
