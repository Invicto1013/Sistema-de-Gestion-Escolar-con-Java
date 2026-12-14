package com.unev.sige.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Estado del plan pagado respecto de su fecha de vencimiento. Solo informa: nunca bloquea el uso.
 * {@code hasta} null significa que no hay pagos registrados y entonces no hay nada que avisar.
 */
public record VencimientoPlan(Estado estado, long dias, LocalDate hasta) {

    public enum Estado { SIN_PAGOS, AL_DIA, POR_VENCER, VENCIDO }

    /** Días de anticipación con los que se empieza a avisar. */
    public static final int UMBRAL_DIAS = 7;

    public static VencimientoPlan evaluar(LocalDate hasta, LocalDate hoy) {
        if (hasta == null) {
            return new VencimientoPlan(Estado.SIN_PAGOS, 0, null);
        }
        long dias = ChronoUnit.DAYS.between(hoy, hasta);
        Estado e = dias < 0 ? Estado.VENCIDO : dias <= UMBRAL_DIAS ? Estado.POR_VENCER : Estado.AL_DIA;
        return new VencimientoPlan(e, dias, hasta);
    }

    /** true si conviene mostrar un aviso. */
    public boolean requiereAviso() {
        return estado == Estado.POR_VENCER || estado == Estado.VENCIDO;
    }

    /** Texto para la persona; vacío si no hay nada que avisar. */
    public String mensaje() {
        return switch (estado) {
            case VENCIDO -> "El plan pagado venció hace " + (-dias) + (dias == -1 ? " día" : " días") + ". Renuévalo para mantenerlo al día; el sistema sigue funcionando.";
            case POR_VENCER -> dias == 0 ? "El plan pagado vence hoy. Renuévalo para no interrumpir el servicio."
                    : "El plan pagado vence en " + dias + (dias == 1 ? " día" : " días") + ". Puedes renovarlo cuando quieras.";
            default -> "";
        };
    }
}
