package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida solicitudes de permiso o licencia de ausencia del personal docente en el SIGE.
 */
public final class ValidadorPermisoAusenciaDocente {

    public enum TipoPermiso { MEDICO, PERSONAL, CAPACITACION, CALAMIDAD }

    private static final int MAX_DIAS = 5;

    public record SolicitudPermisoDocente(
            String codigoPermiso,
            String codigoDocente,
            TipoPermiso tipo,
            int diasSolicitados,
            String docenteSuplente,
            boolean conJustificativo
    ) {}

    public record ResultadoValidacion(boolean aprobado, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Permiso docente aprobado"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorPermisoAusenciaDocente() {}

    public static ResultadoValidacion validar(SolicitudPermisoDocente s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoPermiso() == null || !s.codigoPermiso().matches("^PAD-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato PAD-YYYY-XXXX");
        }
        if (s.codigoDocente() == null || s.codigoDocente().isBlank()) {
            return ResultadoValidacion.rechazar("El código docente es obligatorio");
        }
        if (s.tipo() == null) {
            return ResultadoValidacion.rechazar("El tipo de permiso es obligatorio");
        }
        if (s.diasSolicitados() < 1 || s.diasSolicitados() > MAX_DIAS) {
            return ResultadoValidacion.rechazar("Los días deben estar entre 1 y " + MAX_DIAS);
        }
        if (s.docenteSuplente() == null || s.docenteSuplente().isBlank() || s.docenteSuplente().equals(s.codigoDocente())) {
            return ResultadoValidacion.rechazar("Debe asignarse un docente suplente distinto");
        }
        if (!s.conJustificativo()) {
            return ResultadoValidacion.rechazar("Se requiere documento justificativo");
        }
        return ResultadoValidacion.aprobar();
    }
}
