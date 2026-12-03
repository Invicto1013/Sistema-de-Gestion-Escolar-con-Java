package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el costo por estudiante para excursiones escolares prorrateando gastos fijos y variables en el SIGE.
 */
public final class CalculadorCostoExcursionPorAlumno {

    public record ResultadoCosto(
            BigDecimal costoTotalExcursion,
            BigDecimal costoPorAlumno
    ) {}

    private CalculadorCostoExcursionPorAlumno() {}

    public static ResultadoCosto calcular(
            int cantidadAlumnos, BigDecimal costoTransporteFijo, BigDecimal entradasPorAlumno, BigDecimal refrigerioPorAlumno) {
        Objects.requireNonNull(costoTransporteFijo);
        Objects.requireNonNull(entradasPorAlumno);
        Objects.requireNonNull(refrigerioPorAlumno);
        if (cantidadAlumnos <= 0) throw new IllegalArgumentException("La cantidad de alumnos debe ser positiva");
        if (costoTransporteFijo.compareTo(BigDecimal.ZERO) < 0
                || entradasPorAlumno.compareTo(BigDecimal.ZERO) < 0
                || refrigerioPorAlumno.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Los costos no pueden ser negativos");
        }

        BigDecimal variables = entradasPorAlumno.add(refrigerioPorAlumno).multiply(new BigDecimal(cantidadAlumnos));
        BigDecimal total = costoTransporteFijo.add(variables).setScale(2, RoundingMode.HALF_UP);
        BigDecimal porAlumno = total.divide(new BigDecimal(cantidadAlumnos), 2, RoundingMode.HALF_UP);

        return new ResultadoCosto(total, porAlumno);
    }
}
