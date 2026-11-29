package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calcula el índice de masa corporal referencial para seguimiento preventivo de salud escolar en el SIGE.
 */
public final class CalculadorIndiceNutricionalEscolar {

    public enum CategoriaReferencial { BAJO_PESO, NORMAL, SOBREPESO, ATENCION_MEDICA }

    public record ResultadoNutricional(BigDecimal imc, CategoriaReferencial categoria) {}

    private CalculadorIndiceNutricionalEscolar() {}

    public static ResultadoNutricional calcular(BigDecimal pesoKg, BigDecimal estaturaMetros) {
        Objects.requireNonNull(pesoKg);
        Objects.requireNonNull(estaturaMetros);
        if (pesoKg.compareTo(BigDecimal.ZERO) <= 0 || estaturaMetros.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Peso y estatura deben ser positivos");
        }
        BigDecimal estaturaCuadrada = estaturaMetros.multiply(estaturaMetros);
        BigDecimal imc = pesoKg.divide(estaturaCuadrada, 2, RoundingMode.HALF_UP);

        CategoriaReferencial cat;
        if (imc.compareTo(new BigDecimal("18.50")) < 0) cat = CategoriaReferencial.BAJO_PESO;
        else if (imc.compareTo(new BigDecimal("25.00")) < 0) cat = CategoriaReferencial.NORMAL;
        else if (imc.compareTo(new BigDecimal("30.00")) < 0) cat = CategoriaReferencial.SOBREPESO;
        else cat = CategoriaReferencial.ATENCION_MEDICA;

        return new ResultadoNutricional(imc, cat);
    }
}
