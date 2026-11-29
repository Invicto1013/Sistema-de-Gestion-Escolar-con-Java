package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Valida y calcula el resultado de encuestas de satisfacción aplicadas a padres y tutores en el SIGE.
 */
public final class ValidadorEncuestaSatisfaccionFamiliar {

    public enum NivelSatisfaccion { EXCELENTE, BUENA, REGULAR, POR_MEJORAR }

    public record RespuestaEncuesta(
            String codigoEncuesta,
            int calidadEnsenanza,
            int comunicacionEscolar,
            int seguridadInstalaciones,
            int atencionAdministrativa
    ) {}

    public record ResultadoEncuesta(BigDecimal promedio, NivelSatisfaccion nivel) {}

    private ValidadorEncuestaSatisfaccionFamiliar() {}

    public static ResultadoEncuesta evaluar(RespuestaEncuesta r) {
        Objects.requireNonNull(r, "La encuesta no puede ser nula");
        if (r.codigoEncuesta() == null || !r.codigoEncuesta().matches("^ENC-\\d{4}-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato ENC-YYYY-XXXX");
        }
        validarEscala(r.calidadEnsenanza(), "Calidad de enseñanza");
        validarEscala(r.comunicacionEscolar(), "Comunicación escolar");
        validarEscala(r.seguridadInstalaciones(), "Seguridad e instalaciones");
        validarEscala(r.atencionAdministrativa(), "Atención administrativa");

        int suma = r.calidadEnsenanza() + r.comunicacionEscolar()
                + r.seguridadInstalaciones() + r.atencionAdministrativa();
        BigDecimal promedio = new BigDecimal(suma)
                .divide(new BigDecimal("4"), 2, RoundingMode.HALF_UP);

        NivelSatisfaccion nivel;
        if (promedio.compareTo(new BigDecimal("4.50")) >= 0) nivel = NivelSatisfaccion.EXCELENTE;
        else if (promedio.compareTo(new BigDecimal("3.50")) >= 0) nivel = NivelSatisfaccion.BUENA;
        else if (promedio.compareTo(new BigDecimal("2.50")) >= 0) nivel = NivelSatisfaccion.REGULAR;
        else nivel = NivelSatisfaccion.POR_MEJORAR;

        return new ResultadoEncuesta(promedio, nivel);
    }

    private static void validarEscala(int valor, String campo) {
        if (valor < 1 || valor > 5) {
            throw new IllegalArgumentException(campo + " debe estar entre 1 y 5");
        }
    }
}
