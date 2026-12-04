package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RecursosEstaticosTest {

    @Test
    void elEtagEsEstableYCambiaConElContenido() {
        String a = RecursosEstaticos.etag("uno".getBytes());
        assertEquals(a, RecursosEstaticos.etag("uno".getBytes()));
        assertFalse(a.equals(RecursosEstaticos.etag("dos".getBytes())));
        assertTrue(a.startsWith("\"") && a.endsWith("\""));
    }

    @Test
    void coincideConVariosValoresYDebiles() {
        String e = "\"abc\"";
        assertTrue(RecursosEstaticos.coincide("\"x\", \"abc\"", e));
        assertTrue(RecursosEstaticos.coincide("W/\"abc\"", e));
        assertTrue(RecursosEstaticos.coincide("*", e));
        assertFalse(RecursosEstaticos.coincide("\"otro\"", e));
        assertFalse(RecursosEstaticos.coincide(null, e));
    }

    @Test
    void cargaLaHojaDeEstilosUnaSolaVez() throws Exception {
        RecursosEstaticos.Recurso a = RecursosEstaticos.cargar(RecursosEstaticos.class, "/com/unev/sige/web/styles.css");
        assertNotNull(a);
        assertSame(a, RecursosEstaticos.cargar(RecursosEstaticos.class, "/com/unev/sige/web/styles.css"));
        assertTrue(RecursosEstaticos.comoTexto(a).length() > 100);
        assertNull(RecursosEstaticos.cargar(RecursosEstaticos.class, "/no/existe.css"));
    }

    @Test
    void elDesplegableDeVisionNoSeSaleDeLaPantallaEnElMenuPlegable() throws Exception {
        String css = new String(RecursosEstaticosTest.class.getResourceAsStream("/com/unev/sige/web/styles.css").readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
        // En la barra plegable el ojo es el primer botón: si el panel se alineara a la derecha (right:0) quedaría cortado a la izquierda.
        assertTrue(css.contains(".topbar-plegable .vision-panel{left:0;right:auto;"));
        assertTrue(css.contains(".topbar:not(.topbar-plegable) .vision-panel{left:0;right:auto;"));
        assertTrue(css.contains(".topbar-plegable .vision-menu{position:static}"));
    }
}
