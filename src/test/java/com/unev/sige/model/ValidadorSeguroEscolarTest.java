package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorSeguroEscolarTest {

    @Test
    @DisplayName("Valida póliza de seguro escolar vigente y con cobertura suficiente")
    void validaPolizaVigente() {
        var poliza = new ValidadorSeguroEscolar.PolizaSeguro(
                "SEG-2026-00412", "SIGE-2026-00045",
                ValidadorSeguroEscolar.Cobertura.INTEGRAL,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                new BigDecimal("150000.00"));

        assertTrue(ValidadorSeguroEscolar.validar(poliza, LocalDate.of(2026, 11, 28)).vigente());
    }

    @Test
    @DisplayName("Rechaza póliza vencida o con cobertura menor al mínimo")
    void rechazaPolizaVencidaOCoberturaBaja() {
        var poliza = new ValidadorSeguroEscolar.PolizaSeguro(
                "SEG-2026-00413", "SIGE-2026-00045",
                ValidadorSeguroEscolar.Cobertura.BASICA,
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                new BigDecimal("60000.00"));

        assertFalse(ValidadorSeguroEscolar.validar(poliza, LocalDate.of(2026, 2, 1)).vigente());
    }
}
