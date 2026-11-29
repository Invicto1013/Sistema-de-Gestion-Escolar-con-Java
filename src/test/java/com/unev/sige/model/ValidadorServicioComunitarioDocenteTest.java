package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorServicioComunitarioDocenteTest {

    @Test
    @DisplayName("Acredita extensión docente con 20 o más horas y evidencia")
    void acreditaExtension() {
        var reg = new ValidadorServicioComunitarioDocente.RegistroExtensionDocente(
                "EXT-2026-0001", "DOC-10", "Alfabetización comunitaria", 24, true);
        var res = ValidadorServicioComunitarioDocente.validar(reg);
        assertTrue(res.acreditado());
        assertEquals(0, res.horasRestantes());
    }

    @Test
    @DisplayName("Rechaza si faltan horas o evidencia")
    void rechazaIncompleto() {
        var reg = new ValidadorServicioComunitarioDocente.RegistroExtensionDocente(
                "EXT-2026-0002", "DOC-10", "Charla", 12, true);
        var res = ValidadorServicioComunitarioDocente.validar(reg);
        assertFalse(res.acreditado());
        assertEquals(8, res.horasRestantes());
    }
}
