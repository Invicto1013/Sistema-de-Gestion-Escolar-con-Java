package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ActualizacionesTest {

    private static final String RESPUESTA = "{\"url\":\"x\",\"tag_name\":\"v1.9.0\",\"draft\":false,\"prerelease\":false,\"assets\":[]}";

    @Test
    void comparaVersionesNumericamente() {
        assertTrue(Actualizaciones.esMasNueva("1.8.1", "v1.9.0"));
        assertTrue(Actualizaciones.esMasNueva("1.9.0", "1.10.0"), "1.10 es mayor que 1.9");
        assertTrue(Actualizaciones.esMasNueva("1.8.1", "1.8.2"));
        assertFalse(Actualizaciones.esMasNueva("1.8.1", "1.8.1"));
        assertFalse(Actualizaciones.esMasNueva("1.9.0", "v1.8.5"));
    }

    @Test
    void valoresIlegiblesNuncaAvisan() {
        assertFalse(Actualizaciones.esMasNueva("1.8.1", null));
        assertFalse(Actualizaciones.esMasNueva("1.8.1", "latest"));
        assertFalse(Actualizaciones.esMasNueva(null, "1.9.0"));
        assertFalse(Actualizaciones.esMasNueva("1.8.1", "1.9"));
        assertFalse(Actualizaciones.esMasNueva("1.8.1", "v2.0.0-beta"));
    }

    @Test
    void leeLaRespuestaDeGitHub() {
        Actualizaciones.Nueva n = Actualizaciones.analizar(RESPUESTA, "1.8.1", "Windows 11").orElseThrow();
        assertEquals("1.9.0", n.version());
        assertEquals(AcercaDe.REPOSITORIO + "/releases/tag/v1.9.0", n.paginaRelease());
        assertEquals(AcercaDe.REPOSITORIO + "/releases/download/v1.9.0/sige-v1.9.0-windows.zip", n.descarga());
    }

    @Test
    void noAvisaSiYaEstaActualizadoOSiEsBorrador() {
        assertTrue(Actualizaciones.analizar(RESPUESTA, "1.9.0", "Windows 11").isEmpty());
        assertTrue(Actualizaciones.analizar(RESPUESTA.replace("\"prerelease\":false", "\"prerelease\":true"), "1.8.1", "Linux").isEmpty());
        assertTrue(Actualizaciones.analizar("{\"message\":\"Not Found\"}", "1.8.1", "Linux").isEmpty());
        assertTrue(Actualizaciones.analizar(null, "1.8.1", "Linux").isEmpty());
    }

    @Test
    void eligeElPaqueteSegunElSistema() {
        assertEquals("windows", Actualizaciones.sistema("Windows 10"));
        assertEquals("macos", Actualizaciones.sistema("Mac OS X"));
        assertEquals("linux", Actualizaciones.sistema("Linux"));
        assertEquals("linux", Actualizaciones.sistema(null));
    }

    @Test
    void laApiApuntaAlRepositorioDelProyecto() {
        assertEquals("https://api.github.com/repos/Invicto1013/Sistema-de-Gestion-Escolar-con-Java/releases/latest", Actualizaciones.urlApi());
    }
}
