package com.unev.sige.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Gestiona eventos culturales, actos cívicos y festivales escolares del SIGE,
 * controlando aforo y confirmaciones de asistencia.
 */
public final class GestorEventoCultural {

    public enum CategoriaEvento { FESTIVAL_ARTE, ACTO_CIVICO, FERIA_LIBRO, CONCIERTO_ESCOLAR, TEATRO }

    private final String codigoEvento;
    private final String nombre;
    private final CategoriaEvento categoria;
    private final LocalDate fecha;
    private final int aforoMaximo;
    private final Set<String> inscritos = new LinkedHashSet<>();

    public GestorEventoCultural(String codigoEvento, String nombre, CategoriaEvento categoria,
                                LocalDate fecha, int aforoMaximo) {
        if (codigoEvento == null || !codigoEvento.matches("^EVT-\\d{4}-\\d{4}$")) {
            throw new IllegalArgumentException("Código inválido; debe tener formato EVT-YYYY-XXXX");
        }
        Objects.requireNonNull(nombre);
        Objects.requireNonNull(categoria);
        Objects.requireNonNull(fecha);
        if (nombre.isBlank()) throw new IllegalArgumentException("El nombre del evento es obligatorio");
        if (aforoMaximo < 10) throw new IllegalArgumentException("El aforo mínimo debe ser 10");
        this.codigoEvento = codigoEvento;
        this.nombre = nombre;
        this.categoria = categoria;
        this.fecha = fecha;
        this.aforoMaximo = aforoMaximo;
    }

    public boolean inscribirParticipante(String identificador) {
        Objects.requireNonNull(identificador);
        if (identificador.isBlank()) throw new IllegalArgumentException("Identificador vacío");
        if (inscritos.size() >= aforoMaximo) return false;
        return inscritos.add(identificador);
    }

    public int cuposDisponibles() {
        return aforoMaximo - inscritos.size();
    }

    public boolean estaLleno() {
        return inscritos.size() >= aforoMaximo;
    }

    public String getCodigoEvento() { return codigoEvento; }
    public String getNombre() { return nombre; }
    public CategoriaEvento getCategoria() { return categoria; }
    public LocalDate getFecha() { return fecha; }
    public int getAforoMaximo() { return aforoMaximo; }
    public Set<String> getInscritos() { return Collections.unmodifiableSet(inscritos); }
}
