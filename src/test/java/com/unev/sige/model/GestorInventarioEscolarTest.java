package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestorInventarioEscolarTest {

    @Test
    @DisplayName("Registra artículos, calcula valor total y filtra deteriorados")
    void gestionaInventario() {
        GestorInventarioEscolar inv = new GestorInventarioEscolar();
        inv.registrarArticulo(new GestorInventarioEscolar.ArticuloInventario(
                "INV-001", "Pupitres", GestorInventarioEscolar.CategoriaArticulo.MOBILIARIO,
                20, new BigDecimal("2500.00"), GestorInventarioEscolar.EstadoArticulo.BUENO));
        inv.registrarArticulo(new GestorInventarioEscolar.ArticuloInventario(
                "INV-002", "Proyector dañado", GestorInventarioEscolar.CategoriaArticulo.EQUIPO_TECNOLOGICO,
                1, new BigDecimal("15000.00"), GestorInventarioEscolar.EstadoArticulo.DETERIORADO));

        assertEquals(new BigDecimal("65000.00"), inv.calcularValorTotalInventario());
        assertEquals(1, inv.obtenerArticulosDeterioro().size());
        assertTrue(inv.buscarPorCodigo("INV-001").isPresent());
    }

    @Test
    @DisplayName("Rechaza códigos sin prefijo INV- o duplicados")
    void rechazaCodigosInvalidos() {
        GestorInventarioEscolar inv = new GestorInventarioEscolar();
        assertThrows(IllegalArgumentException.class, () ->
                new GestorInventarioEscolar.ArticuloInventario(
                        "ART-001", "Silla", GestorInventarioEscolar.CategoriaArticulo.MOBILIARIO,
                        5, new BigDecimal("1000"), GestorInventarioEscolar.EstadoArticulo.NUEVO));

        var art = new GestorInventarioEscolar.ArticuloInventario(
                "INV-003", "Pizarra", GestorInventarioEscolar.CategoriaArticulo.MOBILIARIO,
                2, new BigDecimal("3000"), GestorInventarioEscolar.EstadoArticulo.NUEVO);
        inv.registrarArticulo(art);
        assertThrows(IllegalStateException.class, () -> inv.registrarArticulo(art));
    }
}
