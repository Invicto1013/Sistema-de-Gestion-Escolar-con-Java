package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula el avance hacia la meta anual de lectura escolar y clasifica el hábito lector en el SIGE.
 */
public final class CalculadorMetaLecturaEscolar {

    public enum NivelLector { INICIAL, EN_PROGRESO, DESTACADO, META_CUMPLIDA }

    public record ResultadoLectura(
            int librosLeidos,
            int metaAnual,
            BigDecimal porcentajeAvance,
            NivelLector nivel
    ) {}

    private CalculadorMetaLecturaEscolar() {}

    public static ResultadoLectura calcular(int librosLeidos, int metaAnual) {
        if (metaAnual <= 0) throw new IllegalArgumentException("La meta anual debe ser positiva");
        if (librosLeidos < 0) throw new IllegalArgumentException("Los libros leídos no pueden ser negativos");

        BigDecimal avance = new BigDecimal(librosLeidos)
                .divide(new BigDecimal(metaAnual), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
        if (avance.compareTo(new BigDecimal("100.00")) > 0) {
            avance = new BigDecimal("100.00");
        }

        NivelLector nivel;
        if (librosLeidos >= metaAnual) nivel = NivelLector.META_CUMPLIDA;
        else if (avance.compareTo(new BigDecimal("70.00")) >= 0) nivel = NivelLector.DESTACADO;
        else if (avance.compareTo(new BigDecimal("35.00")) >= 0) nivel = NivelLector.EN_PROGRESO;
        else nivel = NivelLector.INICIAL;

        return new ResultadoLectura(librosLeidos, metaAnual, avance, nivel);
    }
}
