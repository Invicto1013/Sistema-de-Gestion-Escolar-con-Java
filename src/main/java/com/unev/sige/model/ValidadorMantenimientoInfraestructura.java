package com.unev.sige.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida solicitudes y órdenes de mantenimiento de infraestructura escolar en el SIGE.
 */
public final class ValidadorMantenimientoInfraestructura {

    public enum Prioridad { BAJA, MEDIA, ALTA, CRITICA }
    public enum AreaCampus { AULA, LABORATORIO, SANITARIO, ELECTRICIDAD, TECHADO, PATIO }

    public record SolicitudMantenimiento(
            String codigoOrden,
            AreaCampus area,
            String ubicacion,
            String descripcion,
            Prioridad prioridad,
            LocalDate fechaReporte,
            BigDecimal costoEstimado
    ) {}

    public record ResultadoValidacion(boolean valida, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Orden de mantenimiento válida"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private static final BigDecimal TOPE_APROBACION_DIRECTA = new BigDecimal("25000.00");

    private ValidadorMantenimientoInfraestructura() {}

    public static ResultadoValidacion validar(SolicitudMantenimiento s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoOrden() == null || !s.codigoOrden().matches("^MNT-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato MNT-YYYY-XXXX");
        }
        if (s.area() == null || s.prioridad() == null) {
            return ResultadoValidacion.rechazar("Área y prioridad son obligatorias");
        }
        if (s.ubicacion() == null || s.ubicacion().isBlank()) {
            return ResultadoValidacion.rechazar("La ubicación es obligatoria");
        }
        if (s.descripcion() == null || s.descripcion().trim().length() < 10) {
            return ResultadoValidacion.rechazar("La descripción debe tener al menos 10 caracteres");
        }
        if (s.fechaReporte() == null || s.fechaReporte().isAfter(LocalDate.now())) {
            return ResultadoValidacion.rechazar("Fecha de reporte inválida");
        }
        if (s.costoEstimado() == null || s.costoEstimado().compareTo(BigDecimal.ZERO) < 0) {
            return ResultadoValidacion.rechazar("El costo estimado no puede ser negativo");
        }
        return ResultadoValidacion.aprobar();
    }

    public static boolean requiereAprobacionDirectiva(BigDecimal costoEstimado) {
        Objects.requireNonNull(costoEstimado);
        return costoEstimado.compareTo(TOPE_APROBACION_DIRECTA) > 0;
    }
}
