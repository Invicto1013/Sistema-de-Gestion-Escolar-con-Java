package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ValidadorReservaSalonActosTest {

    @Test
    void apruebaReservaDentroDeAforo() {
        var sol = new ValidadorReservaSalonActos.SolicitudSalon(
                "SALON-2026-0001", "Graduación", "Dirección", LocalDate.of(2026, 12, 18), 250);
        assertTrue(ValidadorReservaSalonActos.validar(sol).aprobada());
    }

    @Test
    void rechazaExcesoDeAforo() {
        var sol = new ValidadorReservaSalonActos.SolicitudSalon(
                "SALON-2026-0002", "Graduación", "Dirección", LocalDate.of(2026, 12, 18), 350);
        assertFalse(ValidadorReservaSalonActos.validar(sol).aprobada());
    }
}
