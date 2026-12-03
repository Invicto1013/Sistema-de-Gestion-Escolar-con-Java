package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Evalúa quórum y resultados de votaciones en asambleas generales de padres y tutores del SIGE.
 */
public final class GestorAsambleaGeneralPadres {

    public record RegistroAsamblea(
            String codigoAsamblea,
            int familiasConvocadas,
            int familiasPresentes,
            int votosAFavor,
            int votosEnContra
    ) {}

    public record ResultadoAsamblea(
            boolean quorumValido,
            boolean mocionAprobada,
            BigDecimal porcentajeAsistencia,
            String resumen
    ) {}

    private static final BigDecimal QUORUM_MINIMO_PCT = new BigDecimal("50.00");

    private GestorAsambleaGeneralPadres() {}

    public static ResultadoAsamblea evaluar(RegistroAsamblea a) {
        Objects.requireNonNull(a, "El registro no puede ser nulo");
        if (a.codigoAsamblea() == null || !a.codigoAsamblea().matches("^ASAM-\\d{4}-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato ASAM-YYYY-XXXX");
        }
        if (a.familiasConvocadas() <= 0 || a.familiasPresentes() < 0 || a.familiasPresentes() > a.familiasConvocadas()) {
            throw new IllegalArgumentException("Conteo de familias inválido");
        }
        if (a.votosAFavor() < 0 || a.votosEnContra() < 0 || (a.votosAFavor() + a.votosEnContra()) > a.familiasPresentes()) {
            throw new IllegalArgumentException("Los votos exceden las familias presentes");
        }

        BigDecimal pct = new BigDecimal(a.familiasPresentes())
                .divide(new BigDecimal(a.familiasConvocadas()), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
        boolean quorum = pct.compareTo(QUORUM_MINIMO_PCT) >= 0;
        boolean aprobada = quorum && a.votosAFavor() > a.votosEnContra();

        return new ResultadoAsamblea(quorum, aprobada, pct,
                "Asamblea " + a.codigoAsamblea() + " | Asistencia: " + pct + "% | Moción: " + (aprobada ? "Aprobada" : "No aprobada"));
    }
}
