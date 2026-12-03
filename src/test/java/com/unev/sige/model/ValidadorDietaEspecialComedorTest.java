package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorDietaEspecialComedorTest {

    @Test
    void autorizaDietaConCertificadoYAutorizacion() {
        var sol = new ValidadorDietaEspecialComedor.SolicitudDieta(
                "DIE-2026-0001", "SIGE-2026-00040",
                ValidadorDietaEspecialComedor.TipoDieta.SIN_GLUTEN, true, true);
        assertTrue(ValidadorDietaEspecialComedor.validar(sol).aprobada());
    }

    @Test
    void rechazaSinCertificadoMedico() {
        var sol = new ValidadorDietaEspecialComedor.SolicitudDieta(
                "DIE-2026-0002", "SIGE-2026-00040",
                ValidadorDietaEspecialComedor.TipoDieta.SIN_LACTOSA, false, true);
        assertFalse(ValidadorDietaEspecialComedor.validar(sol).aprobada());
    }
}
