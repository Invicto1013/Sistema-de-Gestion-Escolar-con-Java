package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida la inscripción de padres y tutores en brigadas de voluntariado escolar en el SIGE.
 */
public final class ValidadorVoluntariadoFamiliar {

    public enum Brigada { APOYO_LECTURA, LOGISTICA_EVENTOS, HUERTO_ESCOLAR, SEGURIDAD_VIAL, DECORACION_CULTURAL }

    public record InscripcionVoluntario(
            String codigoVoluntario,
            String nombreTutor,
            Brigada brigada,
            int horasComprometidasMes,
            boolean disponibilidadVerificada
    ) {}

    public record ResultadoValidacion(boolean admitido, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Voluntariado familiar aprobado"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorVoluntariadoFamiliar() {}

    public static ResultadoValidacion validar(InscripcionVoluntario v) {
        Objects.requireNonNull(v, "La inscripción no puede ser nula");
        if (v.codigoVoluntario() == null || !v.codigoVoluntario().matches("^VOL-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato VOL-YYYY-XXXX");
        }
        if (v.nombreTutor() == null || v.nombreTutor().isBlank() || v.brigada() == null) {
            return ResultadoValidacion.rechazar("Nombre del tutor y brigada son obligatorios");
        }
        if (v.horasComprometidasMes() < 2 || v.horasComprometidasMes() > 40) {
            return ResultadoValidacion.rechazar("Las horas comprometidas al mes deben estar entre 2 y 40");
        }
        if (!v.disponibilidadVerificada()) {
            return ResultadoValidacion.rechazar("La disponibilidad horaria debe estar verificada");
        }
        return ResultadoValidacion.aprobar();
    }
}
