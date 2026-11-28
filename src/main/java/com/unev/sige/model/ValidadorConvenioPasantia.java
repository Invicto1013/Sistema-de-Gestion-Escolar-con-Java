package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Valida convenios de pasantía técnico-profesional entre el centro educativo y empresas colaboradoras en el SIGE.
 */
public final class ValidadorConvenioPasantia {

    private static final int HORAS_MINIMAS_PASANTIA = 120;
    private static final int HORAS_MAXIMAS_PASANTIA = 480;

    public record ConvenioPasantia(
            String codigoConvenio,
            String cueEstudiante,
            String empresaReceptora,
            String tutorEmpresarial,
            int horasPactadas,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            boolean seguroActivo
    ) {}

    public record ResultadoValidacion(boolean aprobado, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Convenio de pasantía válido"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorConvenioPasantia() {}

    public static ResultadoValidacion validar(ConvenioPasantia c) {
        Objects.requireNonNull(c, "El convenio no puede ser nulo");
        if (c.codigoConvenio() == null || !c.codigoConvenio().matches("^PAS-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato PAS-YYYY-XXXX");
        }
        if (c.cueEstudiante() == null || !c.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (c.empresaReceptora() == null || c.empresaReceptora().isBlank()
                || c.tutorEmpresarial() == null || c.tutorEmpresarial().isBlank()) {
            return ResultadoValidacion.rechazar("Empresa receptora y tutor empresarial son obligatorios");
        }
        if (c.horasPactadas() < HORAS_MINIMAS_PASANTIA || c.horasPactadas() > HORAS_MAXIMAS_PASANTIA) {
            return ResultadoValidacion.rechazar(
                    "Las horas pactadas deben estar entre " + HORAS_MINIMAS_PASANTIA + " y " + HORAS_MAXIMAS_PASANTIA);
        }
        if (c.fechaInicio() == null || c.fechaFin() == null || !c.fechaFin().isAfter(c.fechaInicio())) {
            return ResultadoValidacion.rechazar("Rango de fechas inválido");
        }
        if (!c.seguroActivo()) {
            return ResultadoValidacion.rechazar("El estudiante debe contar con seguro escolar activo");
        }
        return ResultadoValidacion.aprobar();
    }
}
