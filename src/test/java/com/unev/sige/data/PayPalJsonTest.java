package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PayPalJsonTest {

    private static final String ORDEN = "{\"id\":\"5O190127TN364715T\",\"status\":\"PAYER_ACTION_REQUIRED\",\"links\":["
            + "{\"href\":\"https://api-m.sandbox.paypal.com/v2/checkout/orders/5O190127TN364715T\",\"rel\":\"self\",\"method\":\"GET\"},"
            + "{\"href\":\"https://www.sandbox.paypal.com/checkoutnow?token=5O190127TN364715T\",\"rel\":\"payer-action\",\"method\":\"GET\"}]}";

    private static final String CAPTURA = "{\"id\":\"5O190127TN364715T\",\"status\":\"COMPLETED\",\"purchase_units\":[{\"reference_id\":\"R1\","
            + "\"payments\":{\"captures\":[{\"id\":\"3C679366HH908993F\",\"status\":\"COMPLETED\","
            + "\"amount\":{\"currency_code\":\"USD\",\"value\":\"70.00\"}}]}}]}";

    @Test
    void cuerpoDeOrdenEsJsonConMontoYEscapes() {
        String c = PayPalJson.cuerpoOrden("70.00", "SIGE \"plan\"", "SIGE-1", "https://x.test/r", "https://x.test/c");
        assertTrue(c.contains("\"value\":\"70.00\""));
        assertTrue(c.contains("\"currency_code\":\"USD\""));
        assertTrue(c.contains("SIGE \\\"plan\\\""));
        assertTrue(c.contains("\"return_url\":\"https://x.test/r\""));
        assertTrue(c.contains("\"intent\":\"CAPTURE\""));
    }

    @Test
    void leeLaOrdenYSuEnlaceDeAprobacion() {
        PayPalJson.Orden o = PayPalJson.orden(ORDEN).orElseThrow();
        assertEquals("5O190127TN364715T", o.id());
        assertEquals("https://www.sandbox.paypal.com/checkoutnow?token=5O190127TN364715T", o.urlAprobacion());
    }

    @Test
    void sinEnlaceDePayPalNoHayOrden() {
        assertTrue(PayPalJson.orden("{\"id\":\"ABCDE12345\",\"links\":[{\"href\":\"https://malo.example/x\",\"rel\":\"approve\"}]}").isEmpty());
        assertTrue(PayPalJson.orden("{\"id\":\"ABCDE12345\",\"links\":[]}").isEmpty());
        assertTrue(PayPalJson.orden(null).isEmpty());
        assertTrue(PayPalJson.orden("{\"id\":\"ABCDE12345\",\"links\":[{\"href\":\"https://evilpaypal.com/x\",\"rel\":\"approve\"}]}").isEmpty());
    }

    @Test
    void leeLaCaptura() {
        PayPalJson.Captura c = PayPalJson.captura(CAPTURA).orElseThrow();
        assertTrue(c.completada());
        assertEquals("3C679366HH908993F", c.idCaptura());
        assertEquals("USD", c.moneda());
        assertEquals(0, new BigDecimal("70.00").compareTo(c.valor()));
    }

    @Test
    void unaCapturaSinDatosNoEstaCompletada() {
        assertFalse(PayPalJson.captura("{\"id\":\"ABCDE12345\",\"status\":\"APPROVED\"}").orElseThrow().completada());
        assertFalse(PayPalJson.captura(CAPTURA.replace("\"status\":\"COMPLETED\",\"amount", "\"status\":\"PENDING\",\"amount")).orElseThrow().completada());
        assertTrue(PayPalJson.captura("{}").isEmpty());
    }

    @Test
    void leeTokenYNombreDeError() {
        assertEquals("A21AAFEpH4PsADK7qSS7pSRsgzfENtu", PayPalJson.tokenAcceso("{\"scope\":\"x\",\"access_token\":\"A21AAFEpH4PsADK7qSS7pSRsgzfENtu\",\"expires_in\":32400}").orElseThrow());
        assertTrue(PayPalJson.tokenAcceso("{\"error\":\"invalid_client\"}").isEmpty());
        assertEquals("ORDER_ALREADY_CAPTURED", PayPalJson.nombreError("{\"name\":\"UNPROCESSABLE_ENTITY\",\"details\":[{\"issue\":\"ORDER_ALREADY_CAPTURED\"}]}".replace("UNPROCESSABLE_ENTITY", "ORDER_ALREADY_CAPTURED")));
    }
}
