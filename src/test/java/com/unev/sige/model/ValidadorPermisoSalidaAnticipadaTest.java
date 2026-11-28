package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorPermisoSalidaAnticipadaTest {

    @Test
    @DisplayName("Autoriza salida anticipada válida con permiso de padre")
    void autorizaSalidaValida() {
        var sol = new ValidadorPermisoSalidaAnticipada.SolicitudSalida(
                "SAL-2026-0001", "SIGE-2026-00050",
                LocalTime.of(11, 30),
                ValidadorPermisoSalidaAnticipada.MotivoSalida.CITA_MEDICA,
                true, "Ana López");
        assertTrue(ValidadorPermisoSalidaAnticipada.validar(sol).autorizada());
    }

    @Test
    @DisplayName("Rechaza salida sin autorización del padre")
    void rechazaSinAutorizacion() {
        var sol = new ValidadorPermisoSalidaAnticipada.SolicitudSalida(
                "SAL-2026-0002", "SIGE-2026-00050",
                LocalTime.of(11, 30),
                ValidadorPermisoSalidaAnticipada.MotivoSalida.EMERGENCIA_FAMILIAR,
                false, "Ana López");
        assertFalse(ValidadorPermisoSalidaAnticipada.validar(sol).autorizada());
    }
}
