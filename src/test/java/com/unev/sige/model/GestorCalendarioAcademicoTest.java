package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorCalendarioAcademicoTest {

    @Test
    @DisplayName("Registra eventos y filtra por tipo y rango de fechas")
    void registraEventosYFiltra() {
        GestorCalendarioAcademico cal = new GestorCalendarioAcademico(2026);
        cal.registrarEvento(new GestorCalendarioAcademico.EventoAcademico(
                "CAL-001", "Inicio año escolar", LocalDate.of(2026, 8, 17),
                GestorCalendarioAcademico.TipoEvento.INICIO_PERIODO));
        cal.registrarEvento(new GestorCalendarioAcademico.EventoAcademico(
                "CAL-002", "Día de la Constitución", LocalDate.of(2026, 11, 6),
                GestorCalendarioAcademico.TipoEvento.FERIADO_NACIONAL));

        assertEquals(1, cal.obtenerEventosPorTipo(GestorCalendarioAcademico.TipoEvento.INICIO_PERIODO).size());
        assertFalse(cal.esDiaHabil(LocalDate.of(2026, 11, 6)));
        assertTrue(cal.esDiaHabil(LocalDate.of(2026, 11, 5)));
        assertEquals(4, cal.contarDiasHabilesEnRango(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 6)));
    }

    @Test
    @DisplayName("Rechaza códigos duplicados y rangos inválidos")
    void rechazaDuplicadosYRangoInvalido() {
        GestorCalendarioAcademico cal = new GestorCalendarioAcademico(2026);
        GestorCalendarioAcademico.EventoAcademico ev = new GestorCalendarioAcademico.EventoAcademico(
                "CAL-001", "Examen", LocalDate.of(2026, 10, 1),
                GestorCalendarioAcademico.TipoEvento.EXAMEN_PARCIAL);
        cal.registrarEvento(ev);

        assertThrows(IllegalStateException.class, () -> cal.registrarEvento(ev));
        assertThrows(IllegalArgumentException.class, () ->
                cal.obtenerEventosEnRango(LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 1)));
    }
}
