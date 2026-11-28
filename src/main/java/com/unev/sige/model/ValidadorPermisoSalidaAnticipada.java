package com.unev.sige.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Valida autorizaciones de salida anticipada de estudiantes antes del cierre de la jornada escolar en el SIGE.
 */
public final class ValidadorPermisoSalidaAnticipada {

    public enum MotivoSalida { CITA_MEDICA, EMERGENCIA_FAMILIAR, TRAMITE_LEGAL, REPRESENTACION_ESCOLAR }

    private static final LocalTime HORA_INICIO_JORNADA = LocalTime.of(7, 30);
    private static final LocalTime HORA_FIN_JORNADA = LocalTime.of(16, 0);

    public record SolicitudSalida(
            String codigoSalida,
            String cueEstudiante,
            LocalTime horaSalida,
            MotivoSalida motivo,
            boolean autorizadoPorPadre,
            String personaQueRetira
    ) {}

    public record ResultadoValidacion(boolean autorizada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Salida anticipada autorizada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorPermisoSalidaAnticipada() {}

    public static ResultadoValidacion validar(SolicitudSalida s) {
        Objects.requireNonNull(s, "La solicitud no puede ser nula");
        if (s.codigoSalida() == null || !s.codigoSalida().matches("^SAL-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato SAL-YYYY-XXXX");
        }
        if (s.cueEstudiante() == null || !s.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (s.horaSalida() == null || s.horaSalida().isBefore(HORA_INICIO_JORNADA)
                || !s.horaSalida().isBefore(HORA_FIN_JORNADA)) {
            return ResultadoValidacion.rechazar("La hora de salida anticipada debe estar dentro de la jornada");
        }
        if (s.motivo() == null) {
            return ResultadoValidacion.rechazar("El motivo de salida es obligatorio");
        }
        if (!s.autorizadoPorPadre()) {
            return ResultadoValidacion.rechazar("Se requiere autorización expresa del padre o tutor");
        }
        if (s.personaQueRetira() == null || s.personaQueRetira().isBlank()) {
            return ResultadoValidacion.rechazar("Debe indicarse la persona que retira al estudiante");
        }
        return ResultadoValidacion.aprobar();
    }
}
