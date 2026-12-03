package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorPermisoAusenciaDocenteTest {

    @Test
    void apruebaPermisoConSuplenteYJustificativo() {
        var sol = new ValidadorPermisoAusenciaDocente.SolicitudPermisoDocente(
                "PAD-2026-0001", "DOC-10",
                ValidadorPermisoAusenciaDocente.TipoPermiso.MEDICO, 2, "DOC-15", true);
        assertTrue(ValidadorPermisoAusenciaDocente.validar(sol).aprobado());
    }

    @Test
    void rechazaSinSuplenteDistinto() {
        var sol = new ValidadorPermisoAusenciaDocente.SolicitudPermisoDocente(
                "PAD-2026-0002", "DOC-10",
                ValidadorPermisoAusenciaDocente.TipoPermiso.MEDICO, 2, "DOC-10", true);
        assertFalse(ValidadorPermisoAusenciaDocente.validar(sol).aprobado());
    }
}
