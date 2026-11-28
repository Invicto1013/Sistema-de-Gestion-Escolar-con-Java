package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorEncuestaSatisfaccionFamiliarTest {

    @Test
    @DisplayName("Calcula promedio y nivel de satisfacción excelente")
    void evaluaEncuesta() {
        var resp = new ValidadorEncuestaSatisfaccionFamiliar.RespuestaEncuesta(
                "ENC-2026-0001", 5, 5, 4, 5);
        var res = ValidadorEncuestaSatisfaccionFamiliar.evaluar(resp);
        assertEquals(new BigDecimal("4.75"), res.promedio());
        assertEquals(ValidadorEncuestaSatisfaccionFamiliar.NivelSatisfaccion.EXCELENTE, res.nivel());
    }

    @Test
    @DisplayName("Rechaza puntajes fuera de escala 1-5")
    void rechazaFueraDeEscala() {
        assertThrows(IllegalArgumentException.class, () ->
                ValidadorEncuestaSatisfaccionFamiliar.evaluar(
                        new ValidadorEncuestaSatisfaccionFamiliar.RespuestaEncuesta("ENC-2026-0002", 6, 4, 4, 4)));
    }
}
