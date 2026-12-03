package com.unev.sige.model;

import java.util.Objects;

/**
 * Verifica el protocolo de seguridad previo al recorrido de autobuses escolares en el SIGE.
 */
public final class GestorProtocoloTransporteSeguro {

    public record ChecklistUnidad(
            String codigoInspeccion,
            String ruta,
            boolean cinturonesFuncionales,
            boolean extintorVigente,
            boolean botiquinAbordo,
            boolean licenciaConductorVigente
    ) {}

    public record ResultadoChecklist(boolean habilitada, String mensaje) {
        static ResultadoChecklist aprobar() { return new ResultadoChecklist(true, "Unidad habilitada para ruta escolar"); }
        static ResultadoChecklist rechazar(String razon) { return new ResultadoChecklist(false, razon); }
    }

    private GestorProtocoloTransporteSeguro() {}

    public static ResultadoChecklist verificar(ChecklistUnidad c) {
        Objects.requireNonNull(c, "El checklist no puede ser nulo");
        if (c.codigoInspeccion() == null || !c.codigoInspeccion().matches("^TRN-\\d{4}-\\d{4}$")) {
            return ResultadoChecklist.rechazar("El código debe tener formato TRN-YYYY-XXXX");
        }
        if (c.ruta() == null || c.ruta().isBlank()) {
            return ResultadoChecklist.rechazar("La ruta es obligatoria");
        }
        if (!c.cinturonesFuncionales() || !c.extintorVigente() || !c.botiquinAbordo() || !c.licenciaConductorVigente()) {
            return ResultadoChecklist.rechazar("Incumple requisitos obligatorios de seguridad vial");
        }
        return ResultadoChecklist.aprobar();
    }
}
