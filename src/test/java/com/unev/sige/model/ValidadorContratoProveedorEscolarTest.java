package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorContratoProveedorEscolarTest {

    @Test
    @DisplayName("Valida contrato vigente de proveedor escolar")
    void validaContratoVigente() {
        var con = new ValidadorContratoProveedorEscolar.ContratoProveedor(
                "PROV-2026-0001", "Servicios Limpios SRL",
                ValidadorContratoProveedorEscolar.ServicioContratado.LIMPIEZA,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), new BigDecimal("35000.00"));
        assertTrue(ValidadorContratoProveedorEscolar.validar(con, LocalDate.of(2026, 12, 1)).vigente());
    }

    @Test
    @DisplayName("Rechaza contrato vencido en la fecha consultada")
    void rechazaContratoVencido() {
        var con = new ValidadorContratoProveedorEscolar.ContratoProveedor(
                "PROV-2025-0001", "Servicios Limpios SRL",
                ValidadorContratoProveedorEscolar.ServicioContratado.LIMPIEZA,
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), new BigDecimal("35000.00"));
        assertFalse(ValidadorContratoProveedorEscolar.validar(con, LocalDate.of(2026, 2, 1)).vigente());
    }
}
