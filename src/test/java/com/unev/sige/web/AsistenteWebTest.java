package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class AsistenteWebTest {

    @Test
    void elScriptNoInsertaHtmlNiUsaEval() {
        String js = AsistenteWeb.script();
        assertFalse(js.contains("innerHTML"));
        assertFalse(js.contains("eval("));
        assertFalse(js.contains("document.write"));
        assertTrue(js.contains("textContent"));
        assertFalse(js.contains("<"), "ningún signo < sin escapar: el script es seguro dentro de HTML");
    }

    @Test
    void elScriptEsAccesible() {
        String js = AsistenteWeb.script();
        assertTrue(js.contains("aria-label") && js.contains("aria-expanded") && js.contains("role"));
        assertTrue(js.contains("Escape"), "se cierra con Esc");
        assertTrue(js.contains(AsistenteWeb.RUTA_CONSULTA));
    }

    @Test
    void laRespuestaEsJsonSeguro() {
        String j = AsistenteWeb.json("no puedo guardar una nota");
        assertTrue(j.startsWith("{\"id\":\"nota-no-guarda\""), j);
        assertTrue(j.contains("\"titulo\":") && j.contains("\"texto\":") && j.contains("\"sugerencias\":["));
        assertFalse(j.contains("<"));
        String hostil = AsistenteWeb.json("<script>alert(1)</script>\"");
        assertFalse(hostil.contains("<script>"));
    }

    @Test
    void literalEscapaLoPeligroso() {
        assertEquals("\"a\\\"b\\\\c\\nd\"", AsistenteWeb.literal("a\"b\\c\nd"));
        assertEquals("\"\\u003cscript\\u003e\"", AsistenteWeb.literal("<script>"));
        assertEquals("\"Contraseña\"", AsistenteWeb.literal("Contraseña"));
    }

    @Test
    void laPreguntaSeRecortaAlMaximo() {
        assertEquals(200, AsistenteWeb.recortar("x".repeat(5000)).length());
        assertEquals("", AsistenteWeb.recortar(null));
        assertEquals("hola", AsistenteWeb.recortar("hola"));
    }

    @Test
    void laEtiquetaApuntaAlScriptPropio() {
        assertEquals("<script src='/asistente.js' defer></script>", AsistenteWeb.etiquetaScript());
    }

    @Test
    void losEstilosCubrenTemaOscuroYAltoContraste() throws Exception {
        try (var in = AsistenteWeb.class.getResourceAsStream("/com/unev/sige/web/styles.css")) {
            String css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(css.contains(".asis-fab") && css.contains(".asis-panel"));
            assertTrue(css.contains("html[data-tema=oscuro] .asis-panel") && css.contains("html[data-vision=contraste] .asis-panel"));
        }
    }
}
