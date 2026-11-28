package com.unev.sige.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Valida el registro y control de acceso de visitantes externos al plantel escolar en el SIGE.
 */
public final class ValidadorControlAccesoVisitante {

    private static final LocalTime APERTURA = LocalTime.of(7, 30);
    private static final LocalTime CIERRE = LocalTime.of(17, 30);

    public record RegistroVisita(
            String codigoVisita,
            String nombreVisitante,
            String documentoIdentidad,
            String personaVisitada,
            LocalTime horaIngreso,
            boolean portaGafete
    ) {}

    public record ResultadoAcceso(boolean permitido, String mensaje) {
        static ResultadoAcceso aprobar() { return new ResultadoAcceso(true, "Acceso de visitante autorizado"); }
        static ResultadoAcceso rechazar(String razon) { return new ResultadoAcceso(false, razon); }
    }

    private ValidadorControlAccesoVisitante() {}

    public static ResultadoAcceso validar(RegistroVisita v) {
        Objects.requireNonNull(v, "El registro no puede ser nulo");
        if (v.codigoVisita() == null || !v.codigoVisita().matches("^VIS-\\d{4}-\\d{4}$")) {
            return ResultadoAcceso.rechazar("El código debe tener formato VIS-YYYY-XXXX");
        }
        if (v.nombreVisitante() == null || v.nombreVisitante().isBlank()
                || v.documentoIdentidad() == null || v.documentoIdentidad().isBlank()) {
            return ResultadoAcceso.rechazar("Nombre y documento de identidad son obligatorios");
        }
        if (v.personaVisitada() == null || v.personaVisitada().isBlank()) {
            return ResultadoAcceso.rechazar("Debe indicar a quién visita");
        }
        if (v.horaIngreso() == null || v.horaIngreso().isBefore(APERTURA) || v.horaIngreso().isAfter(CIERRE)) {
            return ResultadoAcceso.rechazar("Ingreso fuera del horario de atención (" + APERTURA + " - " + CIERRE + ")");
        }
        if (!v.portaGafete()) {
            return ResultadoAcceso.rechazar("El visitante debe portar gafete institucional");
        }
        return ResultadoAcceso.aprobar();
    }
}
