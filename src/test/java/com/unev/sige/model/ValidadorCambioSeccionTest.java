package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidadorCambioSeccionTest {

    private static ValidadorCambioSeccion.SolicitudCambio sol(String cue, String o, String d, int cupo, String motivo) {
        return new ValidadorCambioSeccion.SolicitudCambio("CMB-2026-0001", cue, o, d, cupo, motivo);
    }

    @Test
    void apruebaUnCambioValido() {
        assertTrue(ValidadorCambioSeccion.validar(sol("SIGE-2026-00045", "A", "B", 3, "Cambio de horario familiar")).aprobado());
    }

    @Test
    void rechazaCasosInvalidos() {
        assertFalse(ValidadorCambioSeccion.validar(sol("X-1", "A", "B", 3, "Cambio de horario familiar")).aprobado());
        assertFalse(ValidadorCambioSeccion.validar(sol("SIGE-2026-00045", "A", "a", 3, "Cambio de horario familiar")).aprobado());
        assertFalse(ValidadorCambioSeccion.validar(sol("SIGE-2026-00045", "A", "B", 0, "Cambio de horario familiar")).aprobado());
        assertFalse(ValidadorCambioSeccion.validar(sol("SIGE-2026-00045", "A", "B", 3, "corto")).aprobado());
        assertFalse(ValidadorCambioSeccion.validar(new ValidadorCambioSeccion.SolicitudCambio(
                "CMB-1", "SIGE-2026-00045", "A", "B", 3, "Cambio de horario familiar")).aprobado());
    }
}
