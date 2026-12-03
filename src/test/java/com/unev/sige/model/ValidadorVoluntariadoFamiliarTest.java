package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorVoluntariadoFamiliarTest {

    @Test
    @DisplayName("Admite inscripción de tutor en brigada escolar")
    void admiteVoluntario() {
        var ins = new ValidadorVoluntariadoFamiliar.InscripcionVoluntario(
                "VOL-2026-0001", "Carmen Mejía",
                ValidadorVoluntariadoFamiliar.Brigada.APOYO_LECTURA, 8, true);
        assertTrue(ValidadorVoluntariadoFamiliar.validar(ins).admitido());
    }

    @Test
    @DisplayName("Rechaza si no hay disponibilidad verificada")
    void rechazaSinDisponibilidad() {
        var ins = new ValidadorVoluntariadoFamiliar.InscripcionVoluntario(
                "VOL-2026-0002", "Carmen Mejía",
                ValidadorVoluntariadoFamiliar.Brigada.HUERTO_ESCOLAR, 8, false);
        assertFalse(ValidadorVoluntariadoFamiliar.validar(ins).admitido());
    }
}
