package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida recursos didácticos digitales cargados por el profesorado en el SIGE.
 */
public final class ValidadorRecursoDidactico {

    public enum Formato { PDF, VIDEO, PRESENTACION, SIMULADOR }

    private static final int MAX_TAMANO_MB = 50;

    public record RecursoDigital(
            String codigoRecurso,
            String titulo,
            Formato formato,
            int tamanoMb,
            boolean libreDeDerechosAutor
    ) {}

    public record ResultadoValidacion(boolean valido, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Recurso didáctico válido"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorRecursoDidactico() {}

    public static ResultadoValidacion validar(RecursoDigital r) {
        Objects.requireNonNull(r, "El recurso no puede ser nulo");
        if (r.codigoRecurso() == null || !r.codigoRecurso().matches("^DID-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato DID-YYYY-XXXX");
        }
        if (r.titulo() == null || r.titulo().trim().length() < 5) {
            return ResultadoValidacion.rechazar("El título debe tener al menos 5 caracteres");
        }
        if (r.formato() == null) {
            return ResultadoValidacion.rechazar("El formato es obligatorio");
        }
        if (r.tamanoMb() < 1 || r.tamanoMb() > MAX_TAMANO_MB) {
            return ResultadoValidacion.rechazar("El tamaño debe estar entre 1 y " + MAX_TAMANO_MB + " MB");
        }
        if (!r.libreDeDerechosAutor()) {
            return ResultadoValidacion.rechazar("Debe contar con licencia o autorización de uso educativo");
        }
        return ResultadoValidacion.aprobar();
    }
}
