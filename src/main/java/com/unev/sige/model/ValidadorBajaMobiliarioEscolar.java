package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida actas de baja o descargo de mobiliario y equipos escolares obsoletos en el SIGE.
 */
public final class ValidadorBajaMobiliarioEscolar {

    public enum MotivoBaja { DETERIORO_IRREPARABLE, OBSOLESCENCIA, EXTRAVIO, SINIESTRO }

    public record ActaBaja(
            String codigoBaja,
            String codigoArticulo,
            MotivoBaja motivo,
            String dictamenTecnico,
            boolean aprobadoPorDireccion
    ) {}

    public record ResultadoValidacion(boolean procedente, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Baja de mobiliario procedente"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorBajaMobiliarioEscolar() {}

    public static ResultadoValidacion validar(ActaBaja a) {
        Objects.requireNonNull(a, "El acta no puede ser nula");
        if (a.codigoBaja() == null || !a.codigoBaja().matches("^BAJA-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato BAJA-YYYY-XXXX");
        }
        if (a.codigoArticulo() == null || !a.codigoArticulo().startsWith("INV-")) {
            return ResultadoValidacion.rechazar("El código de artículo debe iniciar con INV-");
        }
        if (a.motivo() == null || a.dictamenTecnico() == null || a.dictamenTecnico().trim().length() < 10) {
            return ResultadoValidacion.rechazar("Motivo y dictamen técnico (mín. 10 caracteres) son obligatorios");
        }
        if (!a.aprobadoPorDireccion()) {
            return ResultadoValidacion.rechazar("Requiere aprobación de dirección");
        }
        return ResultadoValidacion.aprobar();
    }
}
