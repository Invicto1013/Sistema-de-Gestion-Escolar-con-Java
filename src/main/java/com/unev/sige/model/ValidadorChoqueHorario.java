package com.unev.sige.model;

import java.time.Duration;
import java.time.LocalTime;

/** Detecta si dos bloques de clase del mismo día se solapan. Un bloque que empieza justo cuando otro termina no choca. */
public final class ValidadorChoqueHorario {

    public record Resultado(boolean choca, long minutosEnConflicto) { }

    private ValidadorChoqueHorario() { }

    public static Resultado evaluar(LocalTime inicioA, LocalTime finA, LocalTime inicioB, LocalTime finB) {
        validar(inicioA, finA, "El bloque actual");
        validar(inicioB, finB, "El bloque nuevo");
        LocalTime desde = inicioA.isAfter(inicioB) ? inicioA : inicioB;
        LocalTime hasta = finA.isBefore(finB) ? finA : finB;
        if (!desde.isBefore(hasta)) return new Resultado(false, 0);
        return new Resultado(true, Duration.between(desde, hasta).toMinutes());
    }

    private static void validar(LocalTime inicio, LocalTime fin, String nombre) {
        if (inicio == null || fin == null) throw new IllegalArgumentException(nombre + " necesita hora de inicio y de fin.");
        if (!inicio.isBefore(fin)) throw new IllegalArgumentException(nombre + " debe terminar después de empezar.");
    }
}
