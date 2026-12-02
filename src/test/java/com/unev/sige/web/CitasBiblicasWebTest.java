package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unev.sige.model.CitasBiblicas;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class CitasBiblicasWebTest {

    @Test
    void elScriptLlevaTodasLasCitasYLosDiezSegundos() {
        String js = CitasBiblicasWeb.script();
        assertTrue(js.contains("SEG=10,"), "el mensaje debe durar 10 segundos");
        for (CitasBiblicas.Cita c : CitasBiblicas.todas()) assertTrue(js.contains(c.referencia()), c.referencia());
        assertTrue(js.contains("setTimeout(cerrar,SEG*1000)"));
    }

    @Test
    void elScriptNoInsertaHtmlNiUsaEval() {
        String js = CitasBiblicasWeb.script();
        assertFalse(js.contains("innerHTML"));
        assertFalse(js.contains("eval("));
        assertFalse(js.contains("document.write"));
        assertTrue(js.contains("textContent"));
        assertFalse(js.contains("<"), "ningún signo < sin escapar: el script es seguro dentro de HTML");
    }

    @Test
    void literalJsEscapaLoPeligroso() {
        assertEquals("\"a\\\"b\\\\c\\nd\"", CitasBiblicasWeb.literalJs("a\"b\\c\nd"));
        assertEquals("\"\\u003cscript\\u003e\"", CitasBiblicasWeb.literalJs("<script>"));
        assertEquals("\"\\u2028\"", CitasBiblicasWeb.literalJs("\u2028"));
        assertEquals("\"Fíate á ti\"", CitasBiblicasWeb.literalJs("Fíate á ti"));
    }

    @Test
    void elBotonYLaEtiquetaDelScriptSonAccesibles() {
        String b = CitasBiblicasWeb.boton();
        assertTrue(b.contains("id='cita-btn'") && b.contains("type='button'") && b.contains("aria-label='Mostrar una cita bíblica'"));
        assertEquals("<script src='/citas.js' defer></script>", CitasBiblicasWeb.etiquetaScript());
    }

    @Test
    void laHojaDeEstilosTieneElMensajeEmergente() throws Exception {
        try (var in = CitasBiblicasWeb.class.getResourceAsStream("/com/unev/sige/web/styles.css")) {
            assertNotNull(in);
            String css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(css.contains(".cita-toast") && css.contains("@keyframes cita-barra") && css.contains(".cita-btn"));
            assertTrue(css.contains("html[data-tema=oscuro] .cita-toast") && css.contains("html[data-vision=contraste] .cita-toast"));
        }
    }
}
