package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida nominaciones de familias destacadas por su participación y apoyo escolar en el SIGE.
 */
public final class ValidadorReconocimientoFamiliar {

    public record Nominacion(
            String codigoNominacion,
            String nombreFamilia,
            int actividadesApoyadas,
            boolean sinIncidenciasPendientes
    ) {}

    public record ResultadoNominacion(boolean elegible, String mensaje) {
        static ResultadoNominacion aprobar() { return new ResultadoNominacion(true, "Familia elegible para reconocimiento"); }
        static ResultadoNominacion rechazar(String razon) { return new ResultadoNominacion(false, razon); }
    }

    private static final int MIN_ACTIVIDADES = 3;

    private ValidadorReconocimientoFamiliar() {}

    public static ResultadoNominacion evaluar(Nominacion n) {
        Objects.requireNonNull(n, "La nominación no puede ser nula");
        if (n.codigoNominacion() == null || !n.codigoNominacion().matches("^REC-\\d{4}-\\d{4}$")) {
            return ResultadoNominacion.rechazar("El código debe tener formato REC-YYYY-XXXX");
        }
        if (n.nombreFamilia() == null || n.nombreFamilia().isBlank()) {
            return ResultadoNominacion.rechazar("El nombre de la familia es obligatorio");
        }
        if (n.actividadesApoyadas() < MIN_ACTIVIDADES) {
            return ResultadoNominacion.rechazar("Requiere haber apoyado al menos " + MIN_ACTIVIDADES + " actividades");
        }
        if (!n.sinIncidenciasPendientes()) {
            return ResultadoNominacion.rechazar("No debe registrar incidencias pendientes");
        }
        return ResultadoNominacion.aprobar();
    }
}
