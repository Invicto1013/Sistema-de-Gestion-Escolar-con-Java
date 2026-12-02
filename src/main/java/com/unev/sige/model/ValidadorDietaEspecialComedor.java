package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida solicitudes de dieta especial por prescripción médica en el comedor escolar del SIGE.
 */
public final class ValidadorDietaEspecialComedor {

    public enum TipoDieta { SIN_GLUTEN, SIN_LACTOSA, HIPOSODICA, DIABETICA, VEGETARIANA }

    public record SolicitudDieta(
            String codigoSolicitud,
            String cueEstudiante,
            TipoDieta tipoDieta,
            boolean certificadoMedicoAdjunto,
            boolean autorizadoPorDireccion
    ) {}

    public record ResultadoValidacion(boolean aprobada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Dieta especial autorizada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorDietaEspecialComedor() {}

    public static ResultadoValidacion validar(SolicitudDieta s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoSolicitud() == null || !s.codigoSolicitud().matches("^DIE-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato DIE-YYYY-XXXX");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (s.tipoDieta() == null) {
            return ResultadoValidacion.rechazar("Debe seleccionar un tipo de dieta");
        }
        if (!s.certificadoMedicoAdjunto() || !s.autorizadoPorDireccion()) {
            return ResultadoValidacion.rechazar("Requiere certificado médico y visto bueno de dirección");
        }
        return ResultadoValidacion.aprobar();
    }
}
