package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el porcentaje de asistencia mensual del personal docente y su estado en el SIGE.
 */
public final class CalculadorAsistenciaDocente {

    public enum EstadoAsistencia { OPTIMA, ACEPTABLE, ALERTA }

    public record ResumenAsistenciaDocente(
            BigDecimal porcentajeAsistencia,
            int inasistenciasTotales,
            EstadoAsistencia estado
    ) {}

    private static final BigDecimal UMBRAL_OPTIMA = new BigDecimal("95.00");
    private static final BigDecimal UMBRAL_ACEPTABLE = new BigDecimal("85.00");

    private CalculadorAsistenciaDocente() {}

    public static ResumenAsistenciaDocente calcular(int diasProgramados, int diasAsistidos) {
        if (diasProgramados <= 0) throw new IllegalArgumentException("Los días programados deben ser positivos");
        if (diasAsistidos < 0 || diasAsistidos > diasProgramados) {
            throw new IllegalArgumentException("Días asistidos fuera de rango");
        }
        BigDecimal porcentaje = new BigDecimal(diasAsistidos)
                .divide(new BigDecimal(diasProgramados), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);

        EstadoAsistencia estado;
        if (porcentaje.compareTo(UMBRAL_OPTIMA) >= 0) estado = EstadoAsistencia.OPTIMA;
        else if (porcentaje.compareTo(UMBRAL_ACEPTABLE) >= 0) estado = EstadoAsistencia.ACEPTABLE;
        else estado = EstadoAsistencia.ALERTA;

        return new ResumenAsistenciaDocente(porcentaje, diasProgramados - diasAsistidos, estado);
    }
}
