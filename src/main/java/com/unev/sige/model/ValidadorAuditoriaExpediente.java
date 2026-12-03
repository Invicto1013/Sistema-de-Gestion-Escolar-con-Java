package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Audita la completitud de documentos obligatorios en el expediente estudiantil del SIGE.
 */
public final class ValidadorAuditoriaExpediente {

    public enum DocumentoRequerido {
        ACTA_NACIMIENTO, CERTIFICADO_SALUD, FOTO_CARNET,
        RECORD_NOTAS_PREVIO, CEDULA_TUTOR, COMPROMISO_CONVIVENCIA
    }

    public record ResultadoAuditoria(
            String codigoAuditoria,
            boolean completo,
            BigDecimal porcentajeCumplimiento,
            Set<DocumentoRequerido> faltantes
    ) {}

    private ValidadorAuditoriaExpediente() {}

    public static ResultadoAuditoria auditar(String codigoAuditoria, Set<DocumentoRequerido> entregados) {
        if (codigoAuditoria == null || !codigoAuditoria.startsWith("AUD-")) {
            throw new IllegalArgumentException("Código de auditoría debe iniciar con AUD-");
        }
        Objects.requireNonNull(entregados, "El conjunto de documentos no puede ser nulo");

        EnumSet<DocumentoRequerido> faltantes = EnumSet.allOf(DocumentoRequerido.class);
        faltantes.removeAll(entregados);

        int total = DocumentoRequerido.values().length;
        int presentes = total - faltantes.size();
        BigDecimal porcentaje = new BigDecimal(presentes)
                .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);

        return new ResultadoAuditoria(
                codigoAuditoria,
                faltantes.isEmpty(),
                porcentaje,
                Collections.unmodifiableSet(faltantes));
    }
}
