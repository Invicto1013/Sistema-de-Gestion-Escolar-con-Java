package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorPlanRefuerzoAcademicoTest {

    @Test
    @DisplayName("Aprueba plan válido para estudiante con nota menor a 70")
    void apruebaPlanValido() {
        var plan = new ValidadorPlanRefuerzoAcademico.PlanRefuerzo(
                "REF-2026-001", "SIGE-2026-00010", "Matemática",
                new BigDecimal("62.50"), 8,
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 30),
                ValidadorPlanRefuerzoAcademico.EstatusRefuerzo.ACTIVO);

        var res = ValidadorPlanRefuerzoAcademico.validar(plan);
        assertTrue(res.aprobado());
        assertEquals(new BigDecimal("20.00"),
                ValidadorPlanRefuerzoAcademico.calcularPorcentajeMejora(
                        new BigDecimal("60.00"), new BigDecimal("72.00")));
    }

    @Test
    @DisplayName("Rechaza plan si la nota inicial ya es aprobatoria o fechas inválidas")
    void rechazaPlanInvalido() {
        var planNotaAlta = new ValidadorPlanRefuerzoAcademico.PlanRefuerzo(
                "REF-2026-002", "SIGE-2026-00011", "Historia",
                new BigDecimal("75.00"), 6,
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15),
                ValidadorPlanRefuerzoAcademico.EstatusRefuerzo.ACTIVO);

        assertFalse(ValidadorPlanRefuerzoAcademico.validar(planNotaAlta).aprobado());

        var planCodigoMalo = new ValidadorPlanRefuerzoAcademico.PlanRefuerzo(
                "XXX-001", "SIGE-2026-00011", "Historia",
                new BigDecimal("55.00"), 6,
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15),
                ValidadorPlanRefuerzoAcademico.EstatusRefuerzo.ACTIVO);

        assertFalse(ValidadorPlanRefuerzoAcademico.validar(planCodigoMalo).aprobado());
    }
}
