package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorConvenioPasantiaTest {

    @Test
    @DisplayName("Aprueba convenio de pasantía válido con seguro activo")
    void apruebaConvenioValido() {
        var convenio = new ValidadorConvenioPasantia.ConvenioPasantia(
                "PAS-2026-0012", "SIGE-2026-00201",
                "Tecnología Caribe SRL", "Ing. Carlos Méndez",
                240, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 11, 30), true);

        assertTrue(ValidadorConvenioPasantia.validar(convenio).aprobado());
    }

    @Test
    @DisplayName("Rechaza convenio sin seguro escolar o con horas insuficientes")
    void rechazaConvenioInvalido() {
        var sinSeguro = new ValidadorConvenioPasantia.ConvenioPasantia(
                "PAS-2026-0013", "SIGE-2026-00202",
                "Banco Escolar", "Lic. Ana Ruiz",
                180, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 11, 15), false);
        assertFalse(ValidadorConvenioPasantia.validar(sinSeguro).aprobado());

        var pocasHoras = new ValidadorConvenioPasantia.ConvenioPasantia(
                "PAS-2026-0014", "SIGE-2026-00203",
                "Banco Escolar", "Lic. Ana Ruiz",
                60, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 11, 15), true);
        assertFalse(ValidadorConvenioPasantia.validar(pocasHoras).aprobado());
    }
}
