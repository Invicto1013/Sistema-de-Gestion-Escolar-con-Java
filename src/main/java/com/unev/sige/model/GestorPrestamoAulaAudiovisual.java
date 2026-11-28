package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida reservas del aula audiovisual o salón de actos institucional en el SIGE.
 */
public final class GestorPrestamoAulaAudiovisual {

    public enum EquipoRequerido { PROYECTOR, SONIDO_COMPLETO, VIDEOCONFERENCIA, NINGUNO }

    public record SolicitudAudiovisual(
            String codigoReserva,
            String sala,
            LocalDate fecha,
            int asistentesEstimados,
            int capacidadSala,
            EquipoRequerido equipo,
            boolean requiereTecnico
    ) {}

    public record ResultadoReserva(boolean aprobada, String mensaje) {
        static ResultadoReserva aprobar() { return new ResultadoReserva(true, "Reserva de aula audiovisual aprobada"); }
        static ResultadoReserva rechazar(String razon) { return new ResultadoReserva(false, razon); }
    }

    private GestorPrestamoAulaAudiovisual() {}

    public static ResultadoReserva validar(SolicitudAudiovisual s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoReserva() == null || !s.codigoReserva().matches("^AUDV-\\d{4}-\\d{4}$")) {
            return ResultadoReserva.rechazar("El código debe tener formato AUDV-YYYY-XXXX");
        }
        if (s.sala() == null || s.sala().isBlank()) {
            return ResultadoReserva.rechazar("El nombre de la sala es obligatorio");
        }
        if (s.fecha() == null) {
            return ResultadoReserva.rechazar("La fecha es obligatoria");
        }
        if (s.asistentesEstimados() < 1 || s.asistentesEstimados() > s.capacidadSala()) {
            return ResultadoReserva.rechazar("Los asistentes superan la capacidad de la sala (" + s.capacidadSala() + ")");
        }
        if (s.equipo() == null) {
            return ResultadoReserva.rechazar("Debe seleccionar el equipo requerido");
        }
        return ResultadoReserva.aprobar();
    }
}
