package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida la bitácora de evacuación por aula y conteo completo de estudiantes en simulacros del SIGE.
 */
public final class ValidadorSimulacroEvacuacionAula {

    public record BitacoraAula(
            String codigoBitacora,
            String aula,
            String puntoEncuentro,
            int estudiantesPresentes,
            int estudiantesEvacuados,
            String responsable
    ) {}

    public record ResultadoBitacora(boolean conforme, String mensaje) {
        static ResultadoBitacora aprobar() { return new ResultadoBitacora(true, "Evacuación de aula conforme"); }
        static ResultadoBitacora rechazar(String razon) { return new ResultadoBitacora(false, razon); }
    }

    private ValidadorSimulacroEvacuacionAula() {}

    public static ResultadoBitacora validar(BitacoraAula b) {
        Objects.requireNonNull(b, "La bitácora no puede ser nula");
        if (b.codigoBitacora() == null || !b.codigoBitacora().matches("^EVAC-\\d{4}-\\d{4}$")) {
            return ResultadoBitacora.rechazar("El código debe tener formato EVAC-YYYY-XXXX");
        }
        if (b.aula() == null || b.aula().isBlank() || b.puntoEncuentro() == null || b.puntoEncuentro().isBlank()
                || b.responsable() == null || b.responsable().isBlank()) {
            return ResultadoBitacora.rechazar("Aula, punto de encuentro y responsable son obligatorios");
        }
        if (b.estudiantesPresentes() <= 0 || b.estudiantesEvacuados() != b.estudiantesPresentes()) {
            return ResultadoBitacora.rechazar("El conteo de evacuados no coincide con los estudiantes presentes");
        }
        return ResultadoBitacora.aprobar();
    }
}
