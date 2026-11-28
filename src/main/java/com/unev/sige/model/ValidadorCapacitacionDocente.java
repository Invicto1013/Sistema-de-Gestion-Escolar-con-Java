package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida la formación continua y horas de capacitación anual del personal docente en el SIGE.
 */
public final class ValidadorCapacitacionDocente {

    private static final int HORAS_MINIMAS_ANUALES = 30;

    public record RegistroCapacitacion(
            String codigoCapacitacion,
            String codigoDocente,
            String tema,
            int horasAcreditadas,
            boolean certificadoVerificado
    ) {}

    public record ResultadoValidacion(boolean cumpleMeta, int horasFaltantes, String mensaje) {}

    private ValidadorCapacitacionDocente() {}

    public static ResultadoValidacion validar(RegistroCapacitacion r) {
        Objects.requireNonNull(r, "El registro no puede ser nulo");
        if (r.codigoCapacitacion() == null || !r.codigoCapacitacion().matches("^CAP-\\d{4}-\\d{4}$")) {
            return new ResultadoValidacion(false, HORAS_MINIMAS_ANUALES, "Código inválido; formato CAP-YYYY-XXXX");
        }
        if (r.codigoDocente() == null || r.codigoDocente().isBlank() || r.tema() == null || r.tema().isBlank()) {
            return new ResultadoValidacion(false, HORAS_MINIMAS_ANUALES, "Docente y tema son obligatorios");
        }
        if (r.horasAcreditadas() < 0) {
            return new ResultadoValidacion(false, HORAS_MINIMAS_ANUALES, "Las horas no pueden ser negativas");
        }
        int faltantes = Math.max(0, HORAS_MINIMAS_ANUALES - r.horasAcreditadas());
        if (!r.certificadoVerificado()) {
            return new ResultadoValidacion(false, faltantes, "El certificado aún no ha sido verificado");
        }
        boolean cumple = r.horasAcreditadas() >= HORAS_MINIMAS_ANUALES;
        return new ResultadoValidacion(cumple, faltantes,
                cumple ? "Meta anual de capacitación cumplida" : "Faltan " + faltantes + " horas de formación");
    }
}
