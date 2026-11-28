package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidadorCapacitacionDocenteTest {

    @Test
    void cumpleLaMetaConTreintaHorasYCertificado() {
        var r = ValidadorCapacitacionDocente.validar(new ValidadorCapacitacionDocente.RegistroCapacitacion(
                "CAP-2026-0001", "DOC-10", "Evaluación formativa", 30, true));
        assertTrue(r.cumpleMeta());
        assertEquals(0, r.horasFaltantes());
    }

    @Test
    void informaHorasFaltantesYCertificadoSinVerificar() {
        var parcial = ValidadorCapacitacionDocente.validar(new ValidadorCapacitacionDocente.RegistroCapacitacion(
                "CAP-2026-0001", "DOC-10", "Tema", 24, true));
        assertFalse(parcial.cumpleMeta());
        assertEquals(6, parcial.horasFaltantes());
        assertFalse(ValidadorCapacitacionDocente.validar(new ValidadorCapacitacionDocente.RegistroCapacitacion(
                "CAP-2026-0001", "DOC-10", "Tema", 40, false)).cumpleMeta());
    }

    @Test
    void rechazaDatosInvalidos() {
        assertFalse(ValidadorCapacitacionDocente.validar(new ValidadorCapacitacionDocente.RegistroCapacitacion(
                "x", "DOC-10", "Tema", 40, true)).cumpleMeta());
        assertFalse(ValidadorCapacitacionDocente.validar(new ValidadorCapacitacionDocente.RegistroCapacitacion(
                "CAP-2026-0001", "DOC-10", "Tema", -1, true)).cumpleMeta());
    }
}
