package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class GestorPlanificacionSemanalTest {

    private static GestorPlanificacionSemanal.PlanSemanal plan(String codigo, boolean obj, boolean act, boolean eva) {
        return new GestorPlanificacionSemanal.PlanSemanal(codigo, "DOC-10", "Matemática", LocalDate.of(2026, 11, 30), obj, act, eva);
    }

    @Test
    void apruebaUnPlanCompleto() {
        assertTrue(GestorPlanificacionSemanal.validar(plan("PLN-2026-0001", true, true, true)).aprobado());
    }

    @Test
    void rechazaCodigoYPartesFaltantes() {
        assertFalse(GestorPlanificacionSemanal.validar(plan("PLN-26-1", true, true, true)).aprobado());
        assertFalse(GestorPlanificacionSemanal.validar(plan("PLN-2026-0001", true, false, true)).aprobado());
        assertFalse(GestorPlanificacionSemanal.validar(new GestorPlanificacionSemanal.PlanSemanal(
                "PLN-2026-0001", " ", "Matemática", LocalDate.now(), true, true, true)).aprobado());
        assertFalse(GestorPlanificacionSemanal.validar(new GestorPlanificacionSemanal.PlanSemanal(
                "PLN-2026-0001", "DOC-10", "Matemática", null, true, true, true)).aprobado());
    }
}
