package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida y prioriza reportes de convivencia o acoso escolar para atención de orientación en el SIGE.
 */
public final class ValidadorProtocoloAcosoEscolar {

    public enum Severidad { LEVE, MODERADA, GRAVE, URGENTE }

    public record ReporteConvivencia(
            String codigoReporte,
            String cueAfectado,
            Severidad severidad,
            String descripcion,
            boolean testigosIdentificados
    ) {}

    public record ResultadoProtocolo(boolean valido, boolean requiereIntervencionInmediata, String rutaAtencion) {}

    private ValidadorProtocoloAcosoEscolar() {}

    public static ResultadoProtocolo evaluar(ReporteConvivencia r) {
        Objects.requireNonNull(r, "El reporte no puede ser nulo");
        if (r.codigoReporte() == null || !r.codigoReporte().matches("^CONV-\\d{4}-\\d{4}$")) {
            return new ResultadoProtocolo(false, false, "Código inválido; formato CONV-YYYY-XXXX");
        }
        if (r.cueAfectado() == null || !r.cueAfectado().startsWith("SIGE-")) {
            return new ResultadoProtocolo(false, false, "CUE inválido");
        }
        if (r.severidad() == null || r.descripcion() == null || r.descripcion().trim().length() < 15) {
            return new ResultadoProtocolo(false, false, "Severidad y descripción detallada (mín. 15 caracteres) requeridas");
        }
        boolean inmediata = r.severidad() == Severidad.GRAVE || r.severidad() == Severidad.URGENTE;
        String ruta = inmediata
                ? "Activar Comité de Convivencia, Orientación y citar tutores en 24h"
                : "Seguimiento preventivo por Orientación Escolar";
        return new ResultadoProtocolo(true, inmediata, ruta);
    }
}
