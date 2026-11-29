package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorMantenimientoInfraestructuraTest {

    @Test
    @DisplayName("Aprueba orden de mantenimiento válida y detecta tope directivo")
    void apruebaOrdenValida() {
        var sol = new ValidadorMantenimientoInfraestructura.SolicitudMantenimiento(
                "MNT-2026-0010",
                ValidadorMantenimientoInfraestructura.AreaCampus.ELECTRICIDAD,
                "Pabellón B - Aula 204",
                "Reemplazo de luminarias LED dañadas",
                ValidadorMantenimientoInfraestructura.Prioridad.ALTA,
                LocalDate.now(),
                new BigDecimal("30000.00"));

        assertTrue(ValidadorMantenimientoInfraestructura.validar(sol).valida());
        assertTrue(ValidadorMantenimientoInfraestructura.requiereAprobacionDirectiva(sol.costoEstimado()));
    }

    @Test
    @DisplayName("Rechaza código de orden inválido o descripción corta")
    void rechazaOrdenInvalida() {
        var sol = new ValidadorMantenimientoInfraestructura.SolicitudMantenimiento(
                "ORD-01",
                ValidadorMantenimientoInfraestructura.AreaCampus.AULA,
                "Aula 1", "Corta",
                ValidadorMantenimientoInfraestructura.Prioridad.BAJA,
                LocalDate.now(), new BigDecimal("500.00"));

        assertFalse(ValidadorMantenimientoInfraestructura.validar(sol).valida());
    }
}
