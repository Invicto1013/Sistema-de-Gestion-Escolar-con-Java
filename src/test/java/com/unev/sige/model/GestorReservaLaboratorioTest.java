package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorReservaLaboratorioTest {

    @Test
    @DisplayName("Registra reserva válida y bloquea solapamientos en el mismo laboratorio")
    void bloqueaSolapamientos() {
        GestorReservaLaboratorio gestor = new GestorReservaLaboratorio(30);
        var r1 = new GestorReservaLaboratorio.Reserva(
                "RES-2026-0001", "LAB-QUIMICA", "DOC-10",
                LocalDate.of(2026, 12, 2), LocalTime.of(9, 0), LocalTime.of(11, 0), 25);
        var r2Solapada = new GestorReservaLaboratorio.Reserva(
                "RES-2026-0002", "LAB-QUIMICA", "DOC-11",
                LocalDate.of(2026, 12, 2), LocalTime.of(10, 0), LocalTime.of(12, 0), 20);
        var r3Libre = new GestorReservaLaboratorio.Reserva(
                "RES-2026-0003", "LAB-QUIMICA", "DOC-12",
                LocalDate.of(2026, 12, 2), LocalTime.of(11, 0), LocalTime.of(13, 0), 20);

        assertTrue(gestor.registrarReserva(r1));
        assertFalse(gestor.registrarReserva(r2Solapada));
        assertTrue(gestor.registrarReserva(r3Libre));
    }

    @Test
    @DisplayName("Rechaza reserva que excede la capacidad máxima del laboratorio")
    void rechazaExcesoCapacidad() {
        GestorReservaLaboratorio gestor = new GestorReservaLaboratorio(20);
        var grande = new GestorReservaLaboratorio.Reserva(
                "RES-2026-0004", "LAB-INFO", "DOC-15",
                LocalDate.of(2026, 12, 3), LocalTime.of(8, 0), LocalTime.of(9, 30), 28);

        assertFalse(gestor.registrarReserva(grande));
    }
}
