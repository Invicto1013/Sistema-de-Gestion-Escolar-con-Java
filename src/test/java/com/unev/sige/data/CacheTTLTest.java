package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class CacheTTLTest {

    @Test
    void guardaHastaQueVence() {
        AtomicLong reloj = new AtomicLong(0);
        CacheTTL<String, Integer> c = new CacheTTL<>(1000, 4, reloj::get);
        AtomicInteger cargas = new AtomicInteger();
        assertEquals(Integer.valueOf(1), c.obtener("a", k -> cargas.incrementAndGet()));
        reloj.set(999);
        assertEquals(Integer.valueOf(1), c.obtener("a", k -> cargas.incrementAndGet()));
        reloj.set(1000);
        assertEquals(Integer.valueOf(2), c.obtener("a", k -> cargas.incrementAndGet()));
    }

    @Test
    void invalidarYVaciarForzanNuevaCarga() {
        CacheTTL<String, Integer> c = new CacheTTL<>(1000, 4);
        c.guardar("a", 1);
        assertEquals(Integer.valueOf(1), c.leer("a"));
        c.invalidar("a");
        assertNull(c.leer("a"));
        c.guardar("b", 2);
        c.vaciar();
        assertEquals(0, c.tamano());
    }

    @Test
    void respetaElTope() {
        CacheTTL<Integer, Integer> c = new CacheTTL<>(1000, 2);
        for (int i = 0; i < 10; i++) {
            c.guardar(i, i);
            assertEquals(true, c.tamano() <= 2);
        }
    }

    @Test
    void noGuardaNulos() {
        CacheTTL<String, String> c = new CacheTTL<>(1000, 2);
        assertNull(c.obtener("x", k -> null));
        assertEquals(0, c.tamano());
    }

    @Test
    void validaParametros() {
        assertThrows(IllegalArgumentException.class, () -> new CacheTTL<String, String>(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new CacheTTL<String, String>(1, 0));
    }
}
