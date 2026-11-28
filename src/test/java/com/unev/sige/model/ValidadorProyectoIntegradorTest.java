package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorProyectoIntegradorTest {

    @Test
    @DisplayName("Valida proyecto integrador y calcula nota final ponderada")
    void validaProyectoYNota() {
        var rubrica = new ValidadorProyectoIntegrador.RubricaEvaluacion(
                new BigDecimal("90"), new BigDecimal("85"),
                new BigDecimal("80"), new BigDecimal("92"), new BigDecimal("88"));
        var proyecto = new ValidadorProyectoIntegrador.ProyectoIntegrador(
                "PROY-2026-01", "Sistema de riego automatizado escolar",
                List.of("SIGE-2026-00001", "SIGE-2026-00002"), rubrica);

        var res = ValidadorProyectoIntegrador.validar(proyecto);
        assertTrue(res.valido());
        assertEquals(new BigDecimal("87.20"), res.notaFinal());
        assertTrue(ValidadorProyectoIntegrador.aprobado(rubrica));
    }

    @Test
    @DisplayName("Rechaza proyecto con título corto o exceso de integrantes")
    void rechazaProyectoInvalido() {
        var rubrica = new ValidadorProyectoIntegrador.RubricaEvaluacion(
                new BigDecimal("70"), new BigDecimal("70"),
                new BigDecimal("70"), new BigDecimal("70"), new BigDecimal("70"));
        var proyecto = new ValidadorProyectoIntegrador.ProyectoIntegrador(
                "PROY-2026-02", "Corto",
                List.of("1", "2", "3", "4", "5", "6"), rubrica);

        var res = ValidadorProyectoIntegrador.validar(proyecto);
        assertFalse(res.valido());
        assertNull(res.notaFinal());
    }
}
