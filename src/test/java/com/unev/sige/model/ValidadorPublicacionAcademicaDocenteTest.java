package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorPublicacionAcademicaDocenteTest {

    @Test
    void apruebaPublicacionRevisada() {
        var pub = new ValidadorPublicacionAcademicaDocente.PublicacionDocente(
                "PUBD-2026-0001", "DOC-05", "Guía de laboratorio de física",
                ValidadorPublicacionAcademicaDocente.TipoMaterial.GUIA_DIDACTICA, 12, true);
        assertTrue(ValidadorPublicacionAcademicaDocente.validar(pub).aprobada());
    }

    @Test
    void rechazaSinRevisionCoordinacion() {
        var pub = new ValidadorPublicacionAcademicaDocente.PublicacionDocente(
                "PUBD-2026-0002", "DOC-05", "Guía de laboratorio de física",
                ValidadorPublicacionAcademicaDocente.TipoMaterial.GUIA_DIDACTICA, 12, false);
        assertFalse(ValidadorPublicacionAcademicaDocente.validar(pub).aprobada());
    }
}
