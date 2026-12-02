package com.unev.sige.model;

import java.util.Objects;

/**
 * Valida publicaciones de guías y artículos pedagógicos elaborados por docentes en el SIGE.
 */
public final class ValidadorPublicacionAcademicaDocente {

    public enum TipoMaterial { GUIA_DIDACTICA, ARTICULO_PEDAGOGICO, MANUAL_PRACTICAS, BANCO_EJERCICIOS }

    public record PublicacionDocente(
            String codigoPublicacion,
            String codigoDocente,
            String titulo,
            TipoMaterial tipo,
            int paginas,
            boolean revisadoPorCoordinacion
    ) {}

    public record ResultadoValidacion(boolean aprobada, String mensaje) {
        static ResultadoValidacion aprobar() { return new ResultadoValidacion(true, "Publicación docente aprobada"); }
        static ResultadoValidacion rechazar(String razon) { return new ResultadoValidacion(false, razon); }
    }

    private ValidadorPublicacionAcademicaDocente() {}

    public static ResultadoValidacion validar(PublicacionDocente p) {
        Objects.requireNonNull(p, "La publicación no puede ser nula");
        if (p.codigoPublicacion() == null || !p.codigoPublicacion().matches("^PUBD-\\d{4}-\\d{4}$")) {
            return ResultadoValidacion.rechazar("El código debe tener formato PUBD-YYYY-XXXX");
        }
        if (p.codigoDocente() == null || p.codigoDocente().isBlank() || p.titulo() == null || p.titulo().trim().length() < 8) {
            return ResultadoValidacion.rechazar("Docente y título (mín. 8 caracteres) son obligatorios");
        }
        if (p.tipo() == null || p.paginas() < 2) {
            return ResultadoValidacion.rechazar("Tipo de material válido y mínimo 2 páginas requeridos");
        }
        if (!p.revisadoPorCoordinacion()) {
            return ResultadoValidacion.rechazar("Falta revisión de coordinación académica");
        }
        return ResultadoValidacion.aprobar();
    }
}
