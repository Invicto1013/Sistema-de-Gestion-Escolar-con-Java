package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorEventoCulturalTest {

    @Test
    @DisplayName("Inscribe participantes y controla el aforo máximo")
    void gestionaAforoEvento() {
        GestorEventoCultural evt = new GestorEventoCultural(
                "EVT-2026-0005", "Festival de Poesía",
                GestorEventoCultural.CategoriaEvento.FESTIVAL_ARTE,
                LocalDate.of(2026, 12, 4), 10);

        for (int i = 1; i <= 10; i++) {
            assertTrue(evt.inscribirParticipante("SIGE-2026-000" + i));
        }
        assertTrue(evt.estaLleno());
        assertEquals(0, evt.cuposDisponibles());
        assertFalse(evt.inscribirParticipante("SIGE-2026-00999"));
    }

    @Test
    @DisplayName("Rechaza código inválido o aforo menor al mínimo")
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () ->
                new GestorEventoCultural("BAD-01", "Acto",
                        GestorEventoCultural.CategoriaEvento.ACTO_CIVICO,
                        LocalDate.now(), 50));
        assertThrows(IllegalArgumentException.class, () ->
                new GestorEventoCultural("EVT-2026-0006", "Acto",
                        GestorEventoCultural.CategoriaEvento.ACTO_CIVICO,
                        LocalDate.now(), 5));
    }
}
