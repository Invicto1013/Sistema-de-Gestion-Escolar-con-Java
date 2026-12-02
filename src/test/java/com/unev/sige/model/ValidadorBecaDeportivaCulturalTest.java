package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorBecaDeportivaCulturalTest {

    @Test
    @DisplayName("Aprueba elegibilidad para beca deportiva/cultural con índice >= 78")
    void apruebaPostulacion() {
        var post = new ValidadorBecaDeportivaCultural.PostulacionBeca(
                "BDC-2026-0001", "SIGE-2026-00080",
                ValidadorBecaDeportivaCultural.Disciplina.AJEDREZ,
                new BigDecimal("84.50"), true, true);
        assertTrue(ValidadorBecaDeportivaCultural.validar(post).elegible());
    }

    @Test
    @DisplayName("Rechaza postulación con índice menor a 78")
    void rechazaIndiceBajo() {
        var post = new ValidadorBecaDeportivaCultural.PostulacionBeca(
                "BDC-2026-0002", "SIGE-2026-00080",
                ValidadorBecaDeportivaCultural.Disciplina.BALONCESTO,
                new BigDecimal("74.00"), true, true);
        assertFalse(ValidadorBecaDeportivaCultural.validar(post).elegible());
    }
}
