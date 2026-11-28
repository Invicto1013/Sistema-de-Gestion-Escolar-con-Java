package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidadorControlAccesoVisitanteTest {

    private static ValidadorControlAccesoVisitante.RegistroVisita visita(LocalTime hora, boolean gafete) {
        return new ValidadorControlAccesoVisitante.RegistroVisita("VIS-2026-0001", "Visitante demo", "000-0000000-0",
                "Secretaría", hora, gafete);
    }

    @Test
    void autorizaDentroDelHorarioYConGafete() {
        assertTrue(ValidadorControlAccesoVisitante.validar(visita(LocalTime.of(9, 0), true)).permitido());
        assertTrue(ValidadorControlAccesoVisitante.validar(visita(LocalTime.of(7, 30), true)).permitido());
        assertTrue(ValidadorControlAccesoVisitante.validar(visita(LocalTime.of(17, 30), true)).permitido());
    }

    @Test
    void deniegaFueraDeHorarioSinGafeteOSinDatos() {
        assertFalse(ValidadorControlAccesoVisitante.validar(visita(LocalTime.of(7, 29), true)).permitido());
        assertFalse(ValidadorControlAccesoVisitante.validar(visita(LocalTime.of(17, 31), true)).permitido());
        assertFalse(ValidadorControlAccesoVisitante.validar(visita(LocalTime.of(9, 0), false)).permitido());
        assertFalse(ValidadorControlAccesoVisitante.validar(new ValidadorControlAccesoVisitante.RegistroVisita(
                "VIS-1", "A", "B", "C", LocalTime.of(9, 0), true)).permitido());
        assertFalse(ValidadorControlAccesoVisitante.validar(new ValidadorControlAccesoVisitante.RegistroVisita(
                "VIS-2026-0001", " ", "B", "C", LocalTime.of(9, 0), true)).permitido());
        assertFalse(ValidadorControlAccesoVisitante.validar(new ValidadorControlAccesoVisitante.RegistroVisita(
                "VIS-2026-0001", "A", "B", " ", LocalTime.of(9, 0), true)).permitido());
    }
}
