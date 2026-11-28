package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida solicitudes de cambio de sección de estudiantes dentro del mismo grado en el SIGE.
 */
public final class ValidadorCambioSeccion {

    public record SolicitudCambio(
            String codigoSolicitud,
            String cueEstudiante,
            String seccionOrigen,
            String seccionDestino,
            int cupoDisponibleDestino,
            String motivo
    ) {}

    public record ResultadoValidacion(boolean aprobado, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Cambio de sección aprobado"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorCambioSeccion() {}

    public static ResultadoValidacion validar(SolicitudCambio s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoSolicitud() == null || !s.codigoSolicitud().matches("^CMB-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato CMB-YYYY-XXXX");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (s.seccionOrigen() == null || s.seccionDestino() == null
                || s.seccionOrigen().isBlank() || s.seccionDestino().isBlank()
                || s.seccionOrigen().equalsIgnoreCase(s.seccionDestino())) {
            return ResultadoValidacion.rechazar("Las secciones de origen y destino deben ser distintas");
        }
        if (s.cupoDisponibleDestino() <= 0) {
            return ResultadoValidacion.rechazar("No hay cupo disponible en la sección destino");
        }
        if (s.motivo() == null || s.motivo().trim().length() < 8) {
            return ResultadoValidacion.rechazar("El motivo debe tener al menos 8 caracteres");
        }
        return ResultadoValidacion.aprobar();
    }
}
