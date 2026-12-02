package com.unev.sige.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Gestiona reservas de laboratorios de ciencias, química o informática en el SIGE,
 * evitando solapamientos horarios y exceso de aforo.
 */
public final class GestorReservaLaboratorio {

    public record Reserva(
            String codigoReserva,
            String laboratorio,
            String codigoDocente,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            int cantidadEstudiantes
    ) {
        public Reserva {
            if (codigoReserva == null || !codigoReserva.matches("^RES-\\d{4}-\\d{4}$")) {
                throw new IllegalArgumentException("Código inválido; formato requerido RES-YYYY-XXXX");
            }
            Objects.requireNonNull(laboratorio);
            Objects.requireNonNull(codigoDocente);
            Objects.requireNonNull(fecha);
            Objects.requireNonNull(horaInicio);
            Objects.requireNonNull(horaFin);
            if (!horaFin.isAfter(horaInicio)) {
                throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio");
            }
            if (cantidadEstudiantes < 1) {
                throw new IllegalArgumentException("Debe haber al menos 1 estudiante");
            }
        }
    }

    private final int capacidadMaxima;
    private final List<Reserva> reservas = new ArrayList<>();

    public GestorReservaLaboratorio(int capacidadMaxima) {
        if (capacidadMaxima < 5) throw new IllegalArgumentException("Capacidad mínima: 5");
        this.capacidadMaxima = capacidadMaxima;
    }

    public boolean registrarReserva(Reserva nueva) {
        Objects.requireNonNull(nueva);
        if (nueva.cantidadEstudiantes() > capacidadMaxima) return false;
        boolean conflicto = reservas.stream().anyMatch(r ->
                r.laboratorio().equalsIgnoreCase(nueva.laboratorio())
                && r.fecha().equals(nueva.fecha())
                && r.horaInicio().isBefore(nueva.horaFin())
                && nueva.horaInicio().isBefore(r.horaFin()));
        if (conflicto) return false;
        reservas.add(nueva);
        return true;
    }

    public List<Reserva> getReservas() {
        return Collections.unmodifiableList(reservas);
    }
}
