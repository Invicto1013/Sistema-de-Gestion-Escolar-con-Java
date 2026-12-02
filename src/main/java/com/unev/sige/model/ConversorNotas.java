package com.unev.sige.model;

import java.util.List;

/** Convierte notas de 0 a 100 a su letra (según {@link EscalaCalificaciones}) y a puntos de la escala de 4.0. Referencial. */
public final class ConversorNotas {

    private ConversorNotas() { }

    /** A (90+) = 4.0, B (80+) = 3.0, C (70+) = 2.0, D (60+) = 1.0, F = 0.0. */
    public static double puntos(double nota) {
        validar(nota);
        return switch (EscalaCalificaciones.literal(nota)) {
            case "A" -> 4.0;
            case "B" -> 3.0;
            case "C" -> 2.0;
            case "D" -> 1.0;
            default -> 0.0;
        };
    }

    public static double promedioPuntos(List<Double> notas) {
        if (notas == null || notas.isEmpty()) throw new IllegalArgumentException("Indica al menos una nota.");
        double suma = 0;
        for (double n : notas) suma += puntos(n);
        return Math.round(suma / notas.size() * 100.0) / 100.0;
    }

    private static void validar(double nota) {
        if (nota < 0 || nota > 100) throw new IllegalArgumentException("Las notas deben estar entre 0 y 100.");
    }
}
