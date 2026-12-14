package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import com.unev.sige.model.PagoPlan;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** El cliente de PayPal contra un servidor simulado: cabeceras, cuerpos y los caminos de captura. */
class PayPalClienteSimuladoTest {

    private static HttpServer servidor;
    private static Path carpeta;
    private static final List<String> llamadas = new ArrayList<>();
    private static volatile boolean yaCapturada;
    private static volatile boolean rechazarToken;

    private static final String CAPTURA = "{\\\"id\\\":\\\"ORD12345\\\",\\\"status\\\":\\\"COMPLETED\\\",\\\"purchase_units\\\":[{\\\"payments\\\":"
            + "{\\\"captures\\\":[{\\\"id\\\":\\\"CAP98765\\\",\\\"status\\\":\\\"COMPLETED\\\",\\\"amount\\\":{\\\"currency_code\\\":\\\"USD\\\",\\\"value\\\":\\\"70.00\\\"}}]}}]}";

    private static void responder(com.sun.net.httpserver.HttpExchange x, int codigo, String cuerpo) throws IOException {
        byte[] b = cuerpo.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "application/json");
        x.sendResponseHeaders(codigo, b.length);
        x.getResponseBody().write(b);
        x.close();
    }

    @BeforeAll
    static void arrancar() throws Exception {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/", x -> {
            String ruta = x.getRequestURI().getPath();
            String cuerpoIn = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String auth = x.getRequestHeaders().getFirst("Authorization");
            synchronized (llamadas) {
                llamadas.add(x.getRequestMethod() + " " + ruta + " auth=" + (auth == null ? "" : auth.split(" ")[0])
                        + " reqid=" + x.getRequestHeaders().getFirst("PayPal-Request-Id"));
            }
            if (ruta.equals("/v1/oauth2/token")) {
                String esperado = "Basic " + Base64.getEncoder().encodeToString("cliente-x:secreto-y".getBytes(StandardCharsets.UTF_8));
                if (rechazarToken || !esperado.equals(auth) || !cuerpoIn.equals("grant_type=client_credentials")) {
                    responder(x, 401, "{\"error\":\"invalid_client\"}");
                } else {
                    responder(x, 200, "{\"access_token\":\"TOKEN-DE-PRUEBA-123456\",\"expires_in\":32400}");
                }
            } else if (ruta.equals("/v2/checkout/orders") && x.getRequestMethod().equals("POST")) {
                boolean bien = "Bearer TOKEN-DE-PRUEBA-123456".equals(auth) && cuerpoIn.contains("\"value\":\"70.00\"")
                        && cuerpoIn.contains("\"currency_code\":\"USD\"") && cuerpoIn.contains("\"return_url\":\"https://sitio.test/ret\"");
                responder(x, bien ? 201 : 400, bien ? "{\"id\":\"ORD12345\",\"status\":\"PAYER_ACTION_REQUIRED\",\"links\":[{\"href\":\"https://www.sandbox.paypal.com/checkoutnow?token=ORD12345\",\"rel\":\"payer-action\",\"method\":\"GET\"}]}"
                        : "{\"name\":\"INVALID_REQUEST\"}");
            } else if (ruta.equals("/v2/checkout/orders/ORD12345/capture")) {
                if (yaCapturada) {
                    responder(x, 422, "{\"name\":\"UNPROCESSABLE_ENTITY\",\"details\":[{\"issue\":\"ORDER_ALREADY_CAPTURED\"}]}".replace("UNPROCESSABLE_ENTITY", "ORDER_ALREADY_CAPTURED"));
                } else {
                    responder(x, 201, CAPTURA.replace("\\\"", "\""));
                }
            } else if (ruta.equals("/v2/checkout/orders/ORD12345") && x.getRequestMethod().equals("GET")) {
                responder(x, 200, CAPTURA.replace("\\\"", "\""));
            } else {
                responder(x, 404, "{}");
            }
        });
        servidor.start();
        carpeta = Files.createTempDirectory("sige-paypal");
        Files.writeString(carpeta.resolve("config.properties"), "paypal.client-id=cliente-x\npaypal.client-secret=secreto-y\n");
        System.setProperty("sige.config.dir", carpeta.toString());
        System.setProperty("sige.paypal.base", "http://127.0.0.1:" + servidor.getAddress().getPort());
        ConexionBD.recargar();
    }

    @AfterAll
    static void parar() throws Exception {
        servidor.stop(0);
        System.clearProperty("sige.config.dir");
        System.clearProperty("sige.paypal.base");
        Files.deleteIfExists(carpeta.resolve("config.properties"));
        ConexionBD.recargar();
    }

    @BeforeEach
    void limpiar() {
        synchronized (llamadas) { llamadas.clear(); }
        yaCapturada = false;
        rechazarToken = false;
    }

    @Test
    void estaConfiguradoYEnModoPrueba() {
        assertTrue(PayPalCliente.configurado());
        assertFalse(PayPalCliente.enVivo());
    }

    @Test
    void creaLaOrdenConTokenMontoYReferencia() throws Exception {
        PayPalJson.Orden o = new PayPalCliente().crearOrden(PagoPlan.de("ESTANDAR", "1"), "SIGE-REF-1", "https://sitio.test/ret", "https://sitio.test/can");
        assertEquals("ORD12345", o.id());
        assertEquals("https://www.sandbox.paypal.com/checkoutnow?token=ORD12345", o.urlAprobacion());
        synchronized (llamadas) {
            assertTrue(llamadas.stream().anyMatch(l -> l.startsWith("POST /v1/oauth2/token auth=Basic")));
            assertTrue(llamadas.stream().anyMatch(l -> l.equals("POST /v2/checkout/orders auth=Bearer reqid=SIGE-REF-1")));
        }
    }

    @Test
    void capturaLaOrdenAprobada() throws Exception {
        PayPalJson.Captura c = new PayPalCliente().capturar("ORD12345");
        assertTrue(c.completada());
        assertEquals("CAP98765", c.idCaptura());
        synchronized (llamadas) {
            assertTrue(llamadas.stream().anyMatch(l -> l.equals("POST /v2/checkout/orders/ORD12345/capture auth=Bearer reqid=cap-ORD12345")));
        }
    }

    @Test
    void siYaEstabaCapturadaConsultaLaOrden() throws Exception {
        yaCapturada = true;
        PayPalJson.Captura c = new PayPalCliente().capturar("ORD12345");
        assertTrue(c.completada());
        synchronized (llamadas) {
            assertTrue(llamadas.stream().anyMatch(l -> l.startsWith("GET /v2/checkout/orders/ORD12345")));
        }
    }

    @Test
    void clavesRechazadasDanErrorSinMostrarSecretos() {
        rechazarToken = true;
        IOException e = assertThrows(IOException.class, () -> new PayPalCliente().capturar("ORD12345"));
        assertTrue(e.getMessage().contains("401"));
        assertFalse(e.getMessage().contains("secreto-y"));
        assertFalse(e.getMessage().contains("cliente-x"));
    }
}
