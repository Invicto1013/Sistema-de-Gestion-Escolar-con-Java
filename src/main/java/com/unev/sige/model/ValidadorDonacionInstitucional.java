package com.unev.sige.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida registros y valoración de donaciones institucionales recibidas por el centro educativo en el SIGE.
 */
public final class ValidadorDonacionInstitucional {

    public enum TipoDonacion { LIBROS, EQUIPO_TECNOLOGICO, MOBILIARIO, MATERIAL_DEPORTIVO, APORTE_ECONOMICO }

    public record RegistroDonacion(
            String codigoDonacion,
            String donante,
            TipoDonacion tipo,
            BigDecimal valorEstimado,
            LocalDate fechaRecepcion,
            boolean actaRecibidoFirmada
    ) {}

    public record ResultadoValidacion(boolean aceptada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Donación registrada y validada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorDonacionInstitucional() {}

    public static ResultadoValidacion validar(RegistroDonacion d) {
        Objects.requireNonNull(d, "La donación no puede ser nula");
        if (d.codigoDonacion() == null || !d.codigoDonacion().matches("^DON-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato DON-YYYY-XXXX");
        }
        if (d.donante() == null || d.donante().isBlank()) {
            return ResultadoValidacion.rechazar("El nombre del donante es obligatorio");
        }
        if (d.tipo() == null) {
            return ResultadoValidacion.rechazar("El tipo de donación es obligatorio");
        }
        if (d.valorEstimado() == null || d.valorEstimado().compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoValidacion.rechazar("El valor estimado debe ser positivo");
        }
        if (d.fechaRecepcion() == null) {
            return ResultadoValidacion.rechazar("La fecha de recepción es obligatoria");
        }
        if (!d.actaRecibidoFirmada()) {
            return ResultadoValidacion.rechazar("Se requiere acta de recibido conforme firmada");
        }
        return ResultadoValidacion.aprobar();
    }
}
