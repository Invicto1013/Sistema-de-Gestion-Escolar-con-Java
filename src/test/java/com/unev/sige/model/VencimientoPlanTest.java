package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class VencimientoPlanTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    @Test
    void sinPagosNoAvisa() {
        VencimientoPlan v = VencimientoPlan.evaluar(null, HOY);
        assertEquals(VencimientoPlan.Estado.SIN_PAGOS, v.estado());
        assertFalse(v.requiereAviso());
        assertEquals("", v.mensaje());
    }

    @Test
    void alDiaHastaMasDeSieteDias() {
        assertEquals(VencimientoPlan.Estado.AL_DIA, VencimientoPlan.evaluar(HOY.plusDays(8), HOY).estado());
        assertFalse(VencimientoPlan.evaluar(HOY.plusDays(30), HOY).requiereAviso());
    }

    @Test
    void avisaDesdeSieteDiasAntes() {
        VencimientoPlan v = VencimientoPlan.evaluar(HOY.plusDays(7), HOY);
        assertEquals(VencimientoPlan.Estado.POR_VENCER, v.estado());
        assertTrue(v.requiereAviso());
        assertTrue(v.mensaje().contains("vence en 7 días"));
        assertTrue(VencimientoPlan.evaluar(HOY.plusDays(1), HOY).mensaje().contains("1 día."));
        assertTrue(VencimientoPlan.evaluar(HOY, HOY).mensaje().contains("vence hoy"));
    }

    @Test
    void vencidoDiceCuantosDiasYNoBloquea() {
        VencimientoPlan v = VencimientoPlan.evaluar(HOY.minusDays(3), HOY);
        assertEquals(VencimientoPlan.Estado.VENCIDO, v.estado());
        assertTrue(v.mensaje().contains("venció hace 3 días"));
        assertTrue(v.mensaje().contains("sigue funcionando"));
        assertTrue(VencimientoPlan.evaluar(HOY.minusDays(1), HOY).mensaje().contains("hace 1 día."));
    }
}
