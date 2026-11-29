package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidadorInscripcionNivelacionTest {

    @Test
    void admiteUnoODosAsignaturasConAutorizacion() {
        assertTrue(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-2026-0001", "SIGE-2026-00123", List.of("Matemática"), true)).admitido());
        assertTrue(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-2026-0001", "SIGE-2026-00123", List.of("Matemática", "Lengua"), true)).admitido());
    }

    @Test
    void rechazaTresAsignaturasSinAutorizacionOCodigoInvalido() {
        assertFalse(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-2026-0001", "SIGE-2026-00123", List.of("A", "B", "C"), true)).admitido());
        assertFalse(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-2026-0001", "SIGE-2026-00123", List.of(), true)).admitido());
        assertFalse(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-2026-0001", "SIGE-2026-00123", List.of("A"), false)).admitido());
        assertFalse(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-1", "SIGE-2026-00123", List.of("A"), true)).admitido());
        assertFalse(ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                "NIV-2026-0001", "X-1", List.of("A"), true)).admitido());
    }
}
