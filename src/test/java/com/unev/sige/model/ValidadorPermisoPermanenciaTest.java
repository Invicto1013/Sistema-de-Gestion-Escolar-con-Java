package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorPermisoPermanenciaTest {

    @Test
    @DisplayName("Aprueba solicitud válida dentro del horario permitido")
    void apruebaPermisoValido() {
        var sol = new ValidadorPermisoPermanencia.SolicitudPermiso(
                "PERM-2026-015", "SIGE-2026-00120",
                LocalTime.of(19, 30), 3,
                ValidadorPermisoPermanencia.MotivoPermanencia.PROYECTO_ACADEMICO, true);

        assertTrue(ValidadorPermisoPermanencia.validar(sol).aprobado());
        assertTrue(ValidadorPermisoPermanencia.esHorarioPermitido(LocalTime.of(18, 0)));
    }

    @Test
    @DisplayName("Rechaza permanencia sin autorización de tutor o fuera de hora máxima")
    void rechazaPermisoInvalido() {
        var sinTutor = new ValidadorPermisoPermanencia.SolicitudPermiso(
                "PERM-2026-016", "SIGE-2026-00121",
                LocalTime.of(19, 0), 2,
                ValidadorPermisoPermanencia.MotivoPermanencia.ENSAYO_CULTURAL, false);
        assertFalse(ValidadorPermisoPermanencia.validar(sinTutor).aprobado());

        var muyTarde = new ValidadorPermisoPermanencia.SolicitudPermiso(
                "PERM-2026-017", "SIGE-2026-00122",
                LocalTime.of(22, 0), 1,
                ValidadorPermisoPermanencia.MotivoPermanencia.OTRO, true);
        assertFalse(ValidadorPermisoPermanencia.validar(muyTarde).aprobado());
    }
}
