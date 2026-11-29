package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida registros de simulacros de evacuación y seguridad escolar en el SIGE.
 */
public final class ValidadorProtocoloSimulacro {

    public enum TipoSimulacro { SISMO, INCENDIO, EVACUACION_GENERAL }

    private static final int TIEMPO_MAXIMO_SEGUNDOS = 180;

    public record RegistroSimulacro(
            String codigoSimulacro,
            TipoSimulacro tipo,
            int tiempoEvacuacionSegundos,
            int participantes,
            boolean rutasDespejadas
    ) {}

    public record ResultadoSimulacro(boolean exitoso, String dictamen) {}

    private ValidadorProtocoloSimulacro() {}

    public static ResultadoSimulacro evaluar(RegistroSimulacro s) {
        Objects.requireNonNull(s, "El registro no puede ser nulo");
        if (s.codigoSimulacro() == null || !s.codigoSimulacro().matches("^SIM-\\d{4}-\\d{4}$")) {
            return new ResultadoSimulacro(false, "Código inválido; debe tener formato SIM-YYYY-XXXX");
        }
        if (s.tipo() == null) {
            return new ResultadoSimulacro(false, "El tipo de simulacro es obligatorio");
        }
        if (s.tiempoEvacuacionSegundos() <= 0 || s.participantes() <= 0) {
            return new ResultadoSimulacro(false, "Tiempo y participantes deben ser positivos");
        }
        if (!s.rutasDespejadas()) {
            return new ResultadoSimulacro(false, "Se detectaron obstrucciones en rutas de evacuación");
        }
        if (s.tiempoEvacuacionSegundos() > TIEMPO_MAXIMO_SEGUNDOS) {
            return new ResultadoSimulacro(false,
                    "Tiempo excede el límite de " + TIEMPO_MAXIMO_SEGUNDOS + " segundos");
        }
        return new ResultadoSimulacro(true, "Simulacro exitoso dentro del tiempo objetivo");
    }
}
