package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorDonacionInstitucionalTest {

    @Test
    @DisplayName("Acepta donación válida con acta firmada")
    void aceptaDonacionValida() {
        var don = new ValidadorDonacionInstitucional.RegistroDonacion(
                "DON-2026-0001", "Fundación Lectura",
                ValidadorDonacionInstitucional.TipoDonacion.LIBROS,
                new BigDecimal("25000.00"), LocalDate.of(2026, 11, 20), true);
        assertTrue(ValidadorDonacionInstitucional.validar(don).aceptada());
    }

    @Test
    @DisplayName("Rechaza donación sin acta firmada")
    void rechazaSinActa() {
        var don = new ValidadorDonacionInstitucional.RegistroDonacion(
                "DON-2026-0002", "Fundación Lectura",
                ValidadorDonacionInstitucional.TipoDonacion.LIBROS,
                new BigDecimal("25000.00"), LocalDate.of(2026, 11, 20), false);
        assertFalse(ValidadorDonacionInstitucional.validar(don).aceptada());
    }
}
