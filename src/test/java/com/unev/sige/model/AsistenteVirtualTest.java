package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AsistenteVirtualTest {

    private static String id(String pregunta) {
        return AsistenteVirtual.responder(pregunta).id();
    }

    @Test
    void tieneAmpliaBaseDeAyuda() {
        assertTrue(AsistenteVirtual.cantidadDeTemas() >= 25);
        assertEquals(AsistenteVirtual.cantidadDeTemas(), new HashSet<>(AsistenteVirtual.titulos()).size(), "títulos repetidos");
    }

    @Test
    void cadaTituloLlevaASuPropioTema() {
        Set<String> ids = new HashSet<>();
        for (String titulo : AsistenteVirtual.titulos()) {
            AsistenteVirtual.Respuesta r = AsistenteVirtual.responder(titulo);
            assertEquals(titulo, r.titulo(), "el título debe devolver su propio tema");
            assertTrue(r.texto().length() >= 80, titulo);
            assertTrue(ids.add(r.id()), "id repetido: " + r.id());
        }
    }

    @Test
    void todasLasSugerenciasLlevanAUnTemaReal() {
        List<String> titulos = AsistenteVirtual.titulos();
        for (String t : titulos) {
            for (String s : AsistenteVirtual.responder(t).sugerencias()) {
                assertTrue(titulos.contains(s), "sugerencia sin tema: «" + s + "» (en «" + t + "»)");
            }
        }
        for (String s : AsistenteVirtual.preguntasSugeridas()) {
            assertTrue(titulos.contains(s), "pregunta de ejemplo sin tema: " + s);
        }
    }

    @Test
    void entiendeLosProblemasMasComunes() {
        assertEquals("nota-no-guarda", id("no puedo guardar una nota"));
        assertEquals("nota-no-guarda", id("¿Por qué no se guardan las notas?"));
        assertEquals("olvide-clave", id("se me olvidó la contraseña"));
        assertEquals("olvide-clave", id("Olvidé mi clave"));
        assertEquals("cuenta-bloqueada", id("mi cuenta está bloqueada"));
        assertEquals("nota-final", id("cómo se calcula la nota final"));
        assertEquals("sin-conexion-bd", id("sale error: No se pudo conectar con la base de datos"));
        assertEquals("matricular", id("no puedo inscribirme en una materia"));
        assertEquals("pagina-lenta", id("la página tarda mucho en abrir"));
        assertEquals("planes", id("cuánto cuesta el sistema"));
        assertEquals("padres", id("no aparece mi hijo"));
        assertEquals("dos-pasos", id("el código de verificación no funciona"));
        assertEquals("citas", id("cómo quito las citas bíblicas"));
        assertEquals("reabrir-periodo", id("quiero reabrir un periodo"));
    }

    @Test
    void ignoraAcentosMayusculasYSignos() {
        assertEquals(id("olvide mi contrasena"), id("¡¡OLVIDÉ MI CONTRASEÑA!!"));
        assertEquals("olvide-clave", id("  CONTRASEÑA   olvidada  "));
    }

    @Test
    void laRespuestaSobreRequisitosUsaLaPoliticaReal() {
        AsistenteVirtual.Respuesta r = AsistenteVirtual.responder("requisitos de la contraseña");
        assertEquals("requisitos-clave", r.id());
        assertTrue(r.texto().contains(String.valueOf(PoliticaContrasena.LONGITUD_MINIMA)));
    }

    @Test
    void saludaYAgradece() {
        assertEquals("saludo", id("hola"));
        assertEquals("saludo", id("Buenos días"));
        assertEquals("gracias", id("muchas gracias"));
    }

    @Test
    void sinTemaOVacioDaUnaSalidaUtil() {
        AsistenteVirtual.Respuesta r = AsistenteVirtual.responder("qwertyuiop zxcvb");
        assertEquals("sin-tema", r.id());
        assertTrue(r.sugerencias().size() >= 3);
        assertEquals("vacia", id(""));
        assertEquals("vacia", id(null));
        assertEquals("vacia", id("   ¿?   "));
    }

    @Test
    void unaPreguntaLargaNoRompeNada() {
        String larga = "contraseña ".repeat(5000);
        AsistenteVirtual.Respuesta r = AsistenteVirtual.responder(larga);
        assertNotNull(r);
        assertEquals("olvide-clave", r.id());
    }

    @Test
    void lasSugerenciasSonPocasYSinRepetir() {
        for (String t : AsistenteVirtual.titulos()) {
            List<String> s = AsistenteVirtual.responder(t).sugerencias();
            assertTrue(s.size() <= 3, t);
            assertEquals(s.size(), new HashSet<>(s).size(), t);
            assertTrue(!s.contains(t), "no debe sugerirse a sí mismo: " + t);
        }
    }

    @Test
    void ningunaRespuestaPideDatosSecretos() {
        for (String t : AsistenteVirtual.titulos()) {
            String texto = AsistenteVirtual.responder(t).texto().toLowerCase();
            assertTrue(!texto.contains("envíame tu contraseña") && !texto.contains("dime tu contraseña"), t);
        }
        assertTrue(AsistenteVirtual.presentacion().contains("nunca escribas"));
    }
}
