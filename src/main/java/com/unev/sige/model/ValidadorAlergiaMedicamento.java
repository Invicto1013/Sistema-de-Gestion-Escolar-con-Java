package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida alertas de alergias a medicamentos registradas en la ficha médica escolar del SIGE.
 */
public final class ValidadorAlergiaMedicamento {

    public enum GravedadReaccion { LEVE, MODERADA, ANAFILACTICA }

    public record FichaAlergia(
            String codigoAlerta,
            String cueEstudiante,
            String principioActivo,
            GravedadReaccion gravedad,
            String telefonoEmergencia,
            boolean validadoPorTutor
    ) {}

    public record ResultadoValidacion(boolean registrada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Alerta médica registrada correctamente"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorAlergiaMedicamento() {}

    public static ResultadoValidacion validar(FichaAlergia f) {
        Objects.requireNonNull(f, "La ficha no puede ser nula");
        if (f.codigoAlerta() == null || !f.codigoAlerta().matches("^MED-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato MED-YYYY-XXXX");
        }
        if (f.cueEstudiante() == null || !f.cueEstudiante().startsWith("SIGE-")) {
            return ResultadoValidacion.rechazar("CUE de estudiante inválido");
        }
        if (f.principioActivo() == null || f.principioActivo().isBlank() || f.gravedad() == null) {
            return ResultadoValidacion.rechazar("Medicamento y gravedad son obligatorios");
        }
        if (f.telefonoEmergencia() == null || f.telefonoEmergencia().replaceAll("\\D", "").length() < 10) {
            return ResultadoValidacion.rechazar("Teléfono de emergencia inválido");
        }
        if (!f.validadoPorTutor()) {
            return ResultadoValidacion.rechazar("Debe estar validado por padre o tutor");
        }
        return ResultadoValidacion.aprobar();
    }
}
