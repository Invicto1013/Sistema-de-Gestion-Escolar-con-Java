package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadorHorasSuplenciaDocenteTest {

    @Test
    void sumaElRecargoSoloEnFinDeSemana() {
        var normal = CalculadorHorasSuplenciaDocente.calcular(new CalculadorHorasSuplenciaDocente.RegistroSuplencia(
                "SUP-2026-0001", "DOC-1", 8, new BigDecimal("450"), false));
        assertEquals(new BigDecimal("3600.00"), normal.totalPagar());
        assertEquals(new BigDecimal("0.00"), normal.recargo());
        var finde = CalculadorHorasSuplenciaDocente.calcular(new CalculadorHorasSuplenciaDocente.RegistroSuplencia(
                "SUP-2026-0002", "DOC-1", 8, new BigDecimal("450"), true));
        assertEquals(new BigDecimal("900.00"), finde.recargo());
        assertEquals(new BigDecimal("4500.00"), finde.totalPagar());
    }

    @Test
    void rechazaCodigoHorasYTarifaInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorHorasSuplenciaDocente.calcular(
                new CalculadorHorasSuplenciaDocente.RegistroSuplencia("X", "D", 8, BigDecimal.TEN, false)));
        assertThrows(IllegalArgumentException.class, () -> CalculadorHorasSuplenciaDocente.calcular(
                new CalculadorHorasSuplenciaDocente.RegistroSuplencia("SUP-2026-0001", "D", 41, BigDecimal.TEN, false)));
        assertThrows(IllegalArgumentException.class, () -> CalculadorHorasSuplenciaDocente.calcular(
                new CalculadorHorasSuplenciaDocente.RegistroSuplencia("SUP-2026-0001", "D", 5, BigDecimal.ZERO, false)));
    }
}
