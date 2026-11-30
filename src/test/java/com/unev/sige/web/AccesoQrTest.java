package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AccesoQrTest {

    @Test
    void prefiereLaDireccionConfigurada() {
        assertEquals("https://sige.onrender.com", AccesoQr.urlBase("https://sige.onrender.com/", "otro.com", false));
    }

    @Test
    void rechazaDireccionesConfiguradasInvalidas() {
        assertNull(AccesoQr.urlBase("javascript:alert(1)", "x.com", true));
        assertNull(AccesoQr.urlBase("https://a.com/'><script>", "x.com", true));
    }

    @Test
    void usaElHostSoloSiTieneFormaValida() {
        assertEquals("https://sige.com", AccesoQr.urlBase("", "sige.com", true));
        assertEquals("http://192.168.1.5:8080", AccesoQr.urlBase(null, "192.168.1.5:8080", false));
        assertNull(AccesoQr.urlBase(null, "evil.com/<x>", true));
        assertNull(AccesoQr.urlBase(null, null, true));
    }

    @Test
    void detectaDireccionesLocales() {
        assertTrue(AccesoQr.esLocal("http://localhost:8080"));
        assertTrue(AccesoQr.esLocal("http://127.0.0.1:8080"));
        assertFalse(AccesoQr.esLocal("http://192.168.1.5:8080"));
        assertFalse(AccesoQr.esLocal("https://sige.com"));
    }

    @Test
    void laPaginaMuestraElQrYAvisaSiNoHayDireccion() {
        String ok = AccesoQr.cuerpo("https://sige.com", "data:image/svg+xml;base64,AAA");
        assertTrue(ok.contains("data:image/svg+xml;base64,AAA") && ok.contains("https://sige.com"));
        assertFalse(ok.contains("localhost"));
        assertTrue(AccesoQr.cuerpo(null, "").contains("SIGE_URL_PUBLICA"));
        assertTrue(AccesoQr.cuerpo("http://localhost:8080", "data:x").contains("local"));
    }

    @Test
    void elInicioDeSesionEnlazaALaPagina() {
        assertTrue(AccesoQr.enlace().contains("href='/acceso-qr'"));
    }
}
