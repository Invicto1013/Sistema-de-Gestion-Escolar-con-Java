package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorReunionConsejoTest {

    @Test
    @DisplayName("Gestiona convocatoria, quórum, resoluciones y cierre de acta")
    void flujoCompletoReunion() {
        GestorReunionConsejo reunion = new GestorReunionConsejo(
                "CONS-2026-01", GestorReunionConsejo.TipoReunion.ORDINARIA,
                LocalDateTime.of(2026, 11, 20, 14, 0), 2);

        reunion.convocar("DOC-01");
        reunion.convocar("DOC-02");
        reunion.registrarAsistencia("DOC-01");
        assertFalse(reunion.hayQuorum());

        reunion.registrarAsistencia("DOC-02");
        assertTrue(reunion.hayQuorum());

        reunion.iniciarReunion();
        reunion.agregarResolucion(new GestorReunionConsejo.Resolucion("RES-01", "Aprobar calendario"));
        reunion.finalizarReunion();

        assertEquals(GestorReunionConsejo.EstatusReunion.FINALIZADA, reunion.getEstatus());
        assertTrue(reunion.generarActaResumen().contains("Resoluciones: 1"));
    }

    @Test
    @DisplayName("Impide iniciar reunión sin quórum")
    void impideIniciarSinQuorum() {
        GestorReunionConsejo reunion = new GestorReunionConsejo(
                "CONS-2026-02", GestorReunionConsejo.TipoReunion.EXTRAORDINARIA,
                LocalDateTime.of(2026, 11, 21, 10, 0), 3);
        reunion.convocar("DOC-01");
        reunion.registrarAsistencia("DOC-01");

        assertThrows(IllegalStateException.class, reunion::iniciarReunion);
    }
}
