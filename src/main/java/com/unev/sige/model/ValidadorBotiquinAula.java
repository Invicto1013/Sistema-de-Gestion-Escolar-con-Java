package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Verifica vigencia e inventario básico de botiquines de primeros auxilios en aulas y laboratorios del SIGE.
 */
public final class ValidadorBotiquinAula {

    public record InspeccionBotiquin(
            String codigoBotiquin,
            String ubicacion,
            LocalDate fechaRevision,
            LocalDate proximoVencimientoInsumos,
            boolean tieneGasasYAlcohol,
            boolean tieneVendasYGuantes
    ) {}

    public record ResultadoInspeccion(boolean apto, String mensaje) {
        static ResultadoInspeccion aprobar() { return new ResultadoInspeccion(true, "Botiquín completo y vigente"); }
        static ResultadoInspeccion rechazar(String razon) { return new ResultadoInspeccion(false, razon); }
    }

    private ValidadorBotiquinAula() {}

    public static ResultadoInspeccion evaluar(InspeccionBotiquin b, LocalDate fechaReferencia) {
        Objects.requireNonNull(b, "La inspección no puede ser nula");
        Objects.requireNonNull(fechaReferencia);
        if (b.codigoBotiquin() == null || !b.codigoBotiquin().matches("^BOT-\\d{4}-\\d{4}$")) {
            return ResultadoInspeccion.rechazar("El código debe tener formato BOT-YYYY-XXXX");
        }
        if (b.ubicacion() == null || b.ubicacion().isBlank()) {
            return ResultadoInspeccion.rechazar("La ubicación es obligatoria");
        }
        if (!b.tieneGasasYAlcohol() || !b.tieneVendasYGuantes()) {
            return ResultadoInspeccion.rechazar("Faltan insumos básicos obligatorios");
        }
        if (b.proximoVencimientoInsumos() == null || !b.proximoVencimientoInsumos().isAfter(fechaReferencia)) {
            return ResultadoInspeccion.rechazar("Existen insumos vencidos o próximos a vencer");
        }
        return ResultadoInspeccion.aprobar();
    }
}
