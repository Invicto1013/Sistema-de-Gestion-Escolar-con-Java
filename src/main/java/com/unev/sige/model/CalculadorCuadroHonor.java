package com.unev.sige.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Cuadro de honor: ordena a los estudiantes por promedio y selecciona a quienes cumplen el promedio mínimo
 * y no superan las faltas de conducta permitidas. Los empates en el último puesto se incluyen todos.
 */
public final class CalculadorCuadroHonor {

    public record Aspirante(String nombre, BigDecimal promedio, int faltasConducta) { }

    public record Puesto(int puesto, String nombre, BigDecimal promedio) { }

    public record Resultado(List<Puesto> cuadro, int evaluados, int sinMeritos) { }

    private CalculadorCuadroHonor() { }

    public static Resultado calcular(List<Aspirante> aspirantes, BigDecimal promedioMinimo, int maxFaltas, int cupos) {
        if (aspirantes == null || aspirantes.isEmpty()) throw new IllegalArgumentException("Indica al menos un estudiante.");
        if (cupos <= 0) throw new IllegalArgumentException("Los cupos deben ser positivos.");
        if (maxFaltas < 0) throw new IllegalArgumentException("Las faltas permitidas no pueden ser negativas.");
        for (Aspirante a : aspirantes) {
            if (a.nombre() == null || a.nombre().isBlank()) throw new IllegalArgumentException("Falta el nombre de un estudiante.");
            if (a.promedio().compareTo(BigDecimal.ZERO) < 0 || a.promedio().compareTo(new BigDecimal("100")) > 0)
                throw new IllegalArgumentException("El promedio de " + a.nombre() + " debe estar entre 0 y 100.");
            if (a.faltasConducta() < 0) throw new IllegalArgumentException("Las faltas de " + a.nombre() + " no pueden ser negativas.");
        }
        List<Aspirante> elegibles = aspirantes.stream()
                .filter(a -> a.promedio().compareTo(promedioMinimo) >= 0 && a.faltasConducta() <= maxFaltas)
                .sorted(Comparator.comparing(Aspirante::promedio).reversed().thenComparing(Aspirante::nombre))
                .toList();
        List<Puesto> cuadro = new ArrayList<>();
        int puesto = 0;
        BigDecimal anterior = null;
        for (int i = 0; i < elegibles.size(); i++) {
            Aspirante a = elegibles.get(i);
            if (anterior == null || a.promedio().compareTo(anterior) != 0) puesto = i + 1;
            if (puesto > cupos) break;
            cuadro.add(new Puesto(puesto, a.nombre(), a.promedio()));
            anterior = a.promedio();
        }
        return new Resultado(List.copyOf(cuadro), aspirantes.size(), aspirantes.size() - elegibles.size());
    }
}
