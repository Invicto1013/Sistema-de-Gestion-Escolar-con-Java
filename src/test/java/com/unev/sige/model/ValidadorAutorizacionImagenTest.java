package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorAutorizacionImagenTest {

    @Test
    @DisplayName("Autoriza consentimiento firmado y vigente")
    void autorizaConsentimientoVigente() {
        var cons = new ValidadorAutorizacionImagen.ConsentimientoImagen(
                "IMG-2026-0001", "SIGE-2026-00010",
                ValidadorAutorizacionImagen.UsoPermitido.ANUARIO_ESCOLAR,
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 7, 1), true);
        assertTrue(ValidadorAutorizacionImagen.validar(cons, LocalDate.of(2026, 12, 1)).autorizado());
    }

    @Test
    @DisplayName("Rechaza consentimiento sin firma del tutor")
    void rechazaSinFirma() {
        var cons = new ValidadorAutorizacionImagen.ConsentimientoImagen(
                "IMG-2026-0002", "SIGE-2026-00010",
                ValidadorAutorizacionImagen.UsoPermitido.TODOS,
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 7, 1), false);
        assertFalse(ValidadorAutorizacionImagen.validar(cons, LocalDate.of(2026, 12, 1)).autorizado());
    }
}
