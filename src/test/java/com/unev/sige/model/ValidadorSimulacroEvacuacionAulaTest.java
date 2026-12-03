package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorSimulacroEvacuacionAulaTest {

    @Test
    void apruebaBitacoraConConteoCompleto() {
        var bit = new ValidadorSimulacroEvacuacionAula.BitacoraAula(
                "EVAC-2026-0001", "Aula 201", "Patio Norte", 28, 28, "Prof. Morales");
        assertTrue(ValidadorSimulacroEvacuacionAula.validar(bit).conforme());
    }

    @Test
    void rechazaSiFaltanEstudiantesPorEvacuar() {
        var bit = new ValidadorSimulacroEvacuacionAula.BitacoraAula(
                "EVAC-2026-0002", "Aula 201", "Patio Norte", 28, 26, "Prof. Morales");
        assertFalse(ValidadorSimulacroEvacuacionAula.validar(bit).conforme());
    }
}
