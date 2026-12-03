package com.unev.sige.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Gestiona la conformación y cupo de clubes de lectura escolar en el SIGE.
 */
public final class GestorClubLecturaEscolar {

    private static final int CUPO_MAXIMO = 25;

    private final String codigoClub;
    private final String libroActual;
    private final Set<String> miembros = new LinkedHashSet<>();

    public GestorClubLecturaEscolar(String codigoClub, String libroActual) {
        if (codigoClub == null || !codigoClub.matches("^CLB-\\d{4}-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato CLB-YYYY-XXXX");
        }
        Objects.requireNonNull(libroActual);
        if (libroActual.isBlank()) throw new IllegalArgumentException("El libro actual es obligatorio");
        this.codigoClub = codigoClub;
        this.libroActual = libroActual;
    }

    public boolean agregarMiembro(String cueEstudiante) {
        if (cueEstudiante == null || !cueEstudiante.startsWith("SIGE-")) {
            throw new IllegalArgumentException("CUE de estudiante inválido");
        }
        if (miembros.size() >= CUPO_MAXIMO) return false;
        return miembros.add(cueEstudiante);
    }

    public int cuposDisponibles() {
        return CUPO_MAXIMO - miembros.size();
    }

    public String getCodigoClub() { return codigoClub; }
    public String getLibroActual() { return libroActual; }
    public Set<String> getMiembros() { return Collections.unmodifiableSet(miembros); }
}
