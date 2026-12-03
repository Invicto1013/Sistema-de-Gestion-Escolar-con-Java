package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorBuzonSugerenciasFamiliarTest {

    @Test
    void aceptaSugerenciaDetallada() {
        var sug = new ValidadorBuzonSugerenciasFamiliar.Sugerencia(
                "SUG-2026-0001", ValidadorBuzonSugerenciasFamiliar.Categoria.ACADEMICO,
                "Ampliar horario de biblioteca los viernes por la tarde.", true);
        assertTrue(ValidadorBuzonSugerenciasFamiliar.validar(sug).recibida());
    }

    @Test
    void rechazaDetalleMuyCorto() {
        var sug = new ValidadorBuzonSugerenciasFamiliar.Sugerencia(
                "SUG-2026-0002", ValidadorBuzonSugerenciasFamiliar.Categoria.COMEDOR, "Más agua", false);
        assertFalse(ValidadorBuzonSugerenciasFamiliar.validar(sug).recibida());
    }
}
