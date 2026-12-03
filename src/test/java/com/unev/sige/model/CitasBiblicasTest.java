package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CitasBiblicasTest {

    @Test
    void elMensajeDesapareceALos10Segundos() {
        assertEquals(10, CitasBiblicas.SEGUNDOS_VISIBLE);
    }

    @Test
    void lasCitasSonVersiculosCompletosConSuReferencia() {
        Set<String> referencias = new HashSet<>();
        assertTrue(CitasBiblicas.todas().size() > 100, "el catálogo debe tener más de 100 citas");
        for (CitasBiblicas.Cita c : CitasBiblicas.todas()) {
            assertTrue(c.texto().length() >= 20, c.referencia());
            assertTrue(c.texto().matches(".*[.?!]$"), "el versículo debe terminar en punto: " + c.referencia());
            assertTrue(c.referencia().matches("[1-3]? ?\\p{L}+ \\d{1,3}:\\d{1,3}"), "referencia con formato libro capítulo:versículo: " + c.referencia());
            assertTrue(referencias.add(c.referencia()), "referencia repetida: " + c.referencia());
        }
    }

    @Test
    void elFormatoEnUnaLineaIncluyeLaVersion() {
        CitasBiblicas.Cita c = new CitasBiblicas.Cita("Texto de prueba.", "Salmos 1:1");
        assertEquals("«Texto de prueba.» — Salmos 1:1 (Reina-Valera 1909)", c.enUnaLinea());
    }

    @Test
    void aleatoriaEsRepetibleConLaMismaSemilla() {
        assertEquals(CitasBiblicas.aleatoria(new Random(7)), CitasBiblicas.aleatoria(new Random(7)));
    }

    @Test
    void aleatoriaDistintaNuncaRepiteLaAnterior() {
        Random azar = new Random(1);
        CitasBiblicas.Cita anterior = null;
        Set<CitasBiblicas.Cita> vistas = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            CitasBiblicas.Cita c = CitasBiblicas.aleatoriaDistinta(azar, anterior);
            assertNotEquals(anterior, c);
            vistas.add(c);
            anterior = c;
        }
        assertTrue(vistas.size() > 60, "debe recorrer buena parte de la lista");
    }

    @Test
    void laListaNoSePuedeModificar() {
        try {
            CitasBiblicas.todas().add(new CitasBiblicas.Cita("x", "y"));
            throw new AssertionError("la lista debe ser inmutable");
        } catch (UnsupportedOperationException esperado) {
            // correcto
        }
    }
}
