package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorPrestamoAulaAudiovisualTest {

    @Test
    @DisplayName("Aprueba reserva dentro de capacidad y rechaza exceso de asistentes")
    void validaReservaAudiovisual() {
        var ok = new GestorPrestamoAulaAudiovisual.SolicitudAudiovisual(
                "AUDV-2026-0001", "Salón Magno", LocalDate.of(2026, 12, 5),
                80, 100, GestorPrestamoAulaAudiovisual.EquipoRequerido.SONIDO_COMPLETO, true);
        assertTrue(GestorPrestamoAulaAudiovisual.validar(ok).aprobada());

        var exceso = new GestorPrestamoAulaAudiovisual.SolicitudAudiovisual(
                "AUDV-2026-0002", "Salón Magno", LocalDate.of(2026, 12, 5),
                120, 100, GestorPrestamoAulaAudiovisual.EquipoRequerido.PROYECTOR, false);
        assertFalse(GestorPrestamoAulaAudiovisual.validar(exceso).aprobada());
    }
}
