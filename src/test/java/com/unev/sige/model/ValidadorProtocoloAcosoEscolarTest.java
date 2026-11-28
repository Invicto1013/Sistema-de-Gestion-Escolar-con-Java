package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidadorProtocoloAcosoEscolarTest {

    private static ValidadorProtocoloAcosoEscolar.ReporteConvivencia rep(ValidadorProtocoloAcosoEscolar.Severidad s, String desc) {
        return new ValidadorProtocoloAcosoEscolar.ReporteConvivencia("CONV-2026-0001", "SIGE-2026-00045", s, desc, true);
    }

    @Test
    void lasSeveridadesGraveYUrgenteRequierenIntervencionInmediata() {
        String d = "Situación reportada por el docente de turno.";
        assertTrue(ValidadorProtocoloAcosoEscolar.evaluar(rep(ValidadorProtocoloAcosoEscolar.Severidad.GRAVE, d)).requiereIntervencionInmediata());
        assertTrue(ValidadorProtocoloAcosoEscolar.evaluar(rep(ValidadorProtocoloAcosoEscolar.Severidad.URGENTE, d)).requiereIntervencionInmediata());
        var leve = ValidadorProtocoloAcosoEscolar.evaluar(rep(ValidadorProtocoloAcosoEscolar.Severidad.LEVE, d));
        assertTrue(leve.valido());
        assertFalse(leve.requiereIntervencionInmediata());
    }

    @Test
    void rechazaReportesIncompletos() {
        assertFalse(ValidadorProtocoloAcosoEscolar.evaluar(rep(ValidadorProtocoloAcosoEscolar.Severidad.LEVE, "corta")).valido());
        assertFalse(ValidadorProtocoloAcosoEscolar.evaluar(rep(null, "Descripción suficientemente larga.")).valido());
        assertFalse(ValidadorProtocoloAcosoEscolar.evaluar(new ValidadorProtocoloAcosoEscolar.ReporteConvivencia(
                "X", "SIGE-1", ValidadorProtocoloAcosoEscolar.Severidad.LEVE, "Descripción suficientemente larga.", true)).valido());
        assertFalse(ValidadorProtocoloAcosoEscolar.evaluar(new ValidadorProtocoloAcosoEscolar.ReporteConvivencia(
                "CONV-2026-0001", "X-1", ValidadorProtocoloAcosoEscolar.Severidad.LEVE, "Descripción suficientemente larga.", true)).valido());
    }
}
