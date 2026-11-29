package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida las horas de extensión y servicio comunitario realizadas por el personal docente en el SIGE.
 */
public final class ValidadorServicioComunitarioDocente {

    private static final int HORAS_MINIMAS_CICLO = 20;

    public record RegistroExtensionDocente(
            String codigoRegistro,
            String codigoDocente,
            String actividad,
            int horasAcumuladas,
            boolean evidenciaEntregada
    ) {}

    public record ResultadoValidacion(boolean acreditado, int horasRestantes, String mensaje) {}

    private ValidadorServicioComunitarioDocente() {}

    public static ResultadoValidacion validar(RegistroExtensionDocente r) {
        Objects.requireNonNull(r, "El registro no puede ser nulo");
        if (r.codigoRegistro() == null || !r.codigoRegistro().matches("^EXT-\\d{4}-\\d{4}$")) {
            return new ResultadoValidacion(false, HORAS_MINIMAS_CICLO, "Código inválido; formato EXT-YYYY-XXXX");
        }
        if (r.codigoDocente() == null || r.codigoDocente().isBlank()
                || r.actividad() == null || r.actividad().isBlank()) {
            return new ResultadoValidacion(false, HORAS_MINIMAS_CICLO, "Docente y actividad son obligatorios");
        }
        if (r.horasAcumuladas() < 0) {
            return new ResultadoValidacion(false, HORAS_MINIMAS_CICLO, "Las horas no pueden ser negativas");
        }
        int restantes = Math.max(0, HORAS_MINIMAS_CICLO - r.horasAcumuladas());
        if (!r.evidenciaEntregada()) {
            return new ResultadoValidacion(false, restantes, "Falta entregar evidencia de la actividad");
        }
        boolean cumple = r.horasAcumuladas() >= HORAS_MINIMAS_CICLO;
        return new ResultadoValidacion(cumple, restantes,
                cumple ? "Servicio comunitario docente acreditado" : "Faltan " + restantes + " horas por completar");
    }
}
