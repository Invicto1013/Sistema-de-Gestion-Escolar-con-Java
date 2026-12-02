package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida sesiones agendadas de tutoría individual entre docente y estudiante en el SIGE.
 */
public final class ValidadorTutoriaIndividualDocente {

    public record SesionTutoria(
            String codigoSesion,
            String codigoDocente,
            String cueEstudiante,
            LocalDate fecha,
            int duracionMinutos,
            String tema
    ) {}

    public record ResultadoValidacion(boolean confirmada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Sesión de tutoría confirmada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorTutoriaIndividualDocente() {}

    public static ResultadoValidacion validar(SesionTutoria s) {
        Objects.requireNonNull(s, "La sesión no puede ser nula");
        if (s.codigoSesion() == null || !s.codigoSesion().matches("^TIND-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato TIND-YYYY-XXXX");
        }
        if (s.codigoDocente() == null || s.codigoDocente().isBlank()) {
            return ResultadoValidacion.rechazar("El código docente es obligatorio");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (s.fecha() == null) {
            return ResultadoValidacion.rechazar("La fecha es obligatoria");
        }
        if (s.duracionMinutos() < 15 || s.duracionMinutos() > 60) {
            return ResultadoValidacion.rechazar("La duración debe estar entre 15 y 60 minutos");
        }
        if (s.tema() == null || s.tema().trim().length() < 5) {
            return ResultadoValidacion.rechazar("El tema debe tener al menos 5 caracteres");
        }
        return ResultadoValidacion.aprobar();
    }
}
