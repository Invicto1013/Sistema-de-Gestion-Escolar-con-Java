package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida reservas del salón de actos institucional en el SIGE.
 */
public final class ValidadorReservaSalonActos {

    public record SolicitudSalon(
            String codigoReserva,
            String evento,
            String responsable,
            LocalDate fecha,
            int asistentes
    ) {}

    public record ResultadoReserva(boolean aprobada, String mensaje) {
        static ResultadoReserva aprobar() { return new ResultadoReserva(true, "Reserva del salón de actos aprobada"); }
        static ResultadoReserva rechazar(String razon) { return new ResultadoReserva(false, razon); }
    }

    private static final int AFORO_MAXIMO = 300;

    private ValidadorReservaSalonActos() {}

    public static ResultadoReserva validar(SolicitudSalon s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoReserva() == null || !s.codigoReserva().matches("^SALON-\\d{4}-\\d{4}$")) {
            return ResultadoReserva.rechazar("El código debe tener formato SALON-YYYY-XXXX");
        }
        if (s.evento() == null || s.evento().isBlank() || s.responsable() == null || s.responsable().isBlank()) {
            return ResultadoReserva.rechazar("Evento y responsable son obligatorios");
        }
        if (s.fecha() == null) {
            return ResultadoReserva.rechazar("La fecha es obligatoria");
        }
        if (s.asistentes() < 10 || s.asistentes() > AFORO_MAXIMO) {
            return ResultadoReserva.rechazar("Los asistentes deben estar entre 10 y " + AFORO_MAXIMO);
        }
        return ResultadoReserva.aprobar();
    }
}
