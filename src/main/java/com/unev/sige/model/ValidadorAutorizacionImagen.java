package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida autorizaciones firmadas por padres/tutores para uso de imagen institucional en actividades del SIGE.
 */
public final class ValidadorAutorizacionImagen {

    public enum UsoPermitido { ANUARIO_ESCOLAR, ACTOS_CIVICOS, PUBLICACIONES_INTERNAS, TODOS }

    public record ConsentimientoImagen(
            String codigoConsentimiento,
            String cueEstudiante,
            UsoPermitido uso,
            LocalDate fechaFirma,
            LocalDate fechaVencimiento,
            boolean firmadoPorTutor
    ) {}

    public record ResultadoValidacion(boolean autorizado, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Uso de imagen autorizado"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorAutorizacionImagen() {}

    public static ResultadoValidacion validar(ConsentimientoImagen c, LocalDate fechaConsulta) {
        Objects.requireNonNull(c, "El consentimiento no puede ser nulo");
        Objects.requireNonNull(fechaConsulta, "La fecha de consulta es obligatoria");
        if (c.codigoConsentimiento() == null || !c.codigoConsentimiento().matches("^IMG-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato IMG-YYYY-XXXX");
        }
        if (c.cueEstudiante() == null || !c.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (c.uso() == null) {
            return ResultadoValidacion.rechazar("El alcance de uso es obligatorio");
        }
        if (!c.firmadoPorTutor()) {
            return ResultadoValidacion.rechazar("Falta firma del padre o tutor");
        }
        if (c.fechaFirma() == null || c.fechaVencimiento() == null
                || !c.fechaVencimiento().isAfter(c.fechaFirma())
                || fechaConsulta.isAfter(c.fechaVencimiento())) {
            return ResultadoValidacion.rechazar("El consentimiento está vencido o tiene fechas inválidas");
        }
        return ResultadoValidacion.aprobar();
    }
}
