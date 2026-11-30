package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ReintentosTest {

    @Test
    void reintentaHastaTenerExitoYDuplicaLaEspera() throws Exception {
        AtomicInteger llamadas = new AtomicInteger();
        List<Long> pausas = new ArrayList<>();
        String r = Reintentos.ejecutar(() -> {
            if (llamadas.incrementAndGet() < 3) {
                throw new SQLException("caída");
            }
            return "ok";
        }, 3, 100, e -> true, pausas::add);
        assertEquals("ok", r);
        assertEquals(List.of(100L, 200L), pausas);
    }

    @Test
    void noReintentaLoQueNoEsTransitorio() {
        AtomicInteger llamadas = new AtomicInteger();
        assertThrows(SQLException.class, () -> Reintentos.ejecutar(() -> {
            llamadas.incrementAndGet();
            throw new SQLException("Access denied");
        }, 3, 1, e -> false, p -> { }));
        assertEquals(1, llamadas.get());
    }

    @Test
    void alAgotarLosIntentosLanzaLaUltimaFalla() {
        AtomicInteger llamadas = new AtomicInteger();
        assertThrows(SQLException.class, () -> Reintentos.ejecutar(() -> {
            llamadas.incrementAndGet();
            throw new SQLException("siempre");
        }, 2, 1, e -> true, p -> { }));
        assertEquals(2, llamadas.get());
    }

    @Test
    void exigeAlMenosUnIntento() {
        assertThrows(IllegalArgumentException.class, () -> Reintentos.ejecutar(() -> 1, 0, 1, e -> true, p -> { }));
    }
}
