package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorProtocoloSimulacroTest {

    @Test
    @DisplayName("Evalúa simulacro exitoso dentro del tiempo límite")
    void evaluaSimulacroExitoso() {
        var reg = new ValidadorProtocoloSimulacro.RegistroSimulacro(
                "SIM-2026-0001", ValidadorProtocoloSimulacro.TipoSimulacro.SISMO,
                145, 420, true);
        assertTrue(ValidadorProtocoloSimulacro.evaluar(reg).exitoso());
    }

    @Test
    @DisplayName("Rechaza simulacro si excede 180 segundos o hay obstrucciones")
    void rechazaSimulacroFallido() {
        var lento = new ValidadorProtocoloSimulacro.RegistroSimulacro(
                "SIM-2026-0002", ValidadorProtocoloSimulacro.TipoSimulacro.INCENDIO,
                210, 300, true);
        assertFalse(ValidadorProtocoloSimulacro.evaluar(lento).exitoso());
    }
}
