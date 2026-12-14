package com.unev.sige.data;

import com.unev.sige.model.PagoPlan;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

/**
 * Cliente mínimo de PayPal (Orders v2). Las claves salen de variables de entorno
 * ({@code PAYPAL_CLIENT_ID}, {@code PAYPAL_CLIENT_SECRET}) o de config.properties; nunca del código.
 * {@code PAYPAL_MODO=live} usa el entorno real; por defecto es sandbox (pagos de prueba).
 */
public class PayPalCliente {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    private static String idCliente() {
        return ConexionBD.configuracion("PAYPAL_CLIENT_ID", "paypal.client-id");
    }

    private static String secreto() {
        return ConexionBD.configuracion("PAYPAL_CLIENT_SECRET", "paypal.client-secret");
    }

    public static boolean configurado() {
        String i = idCliente();
        String s = secreto();
        return i != null && !i.isBlank() && s != null && !s.isBlank();
    }

    /** true si los pagos son reales; false = sandbox (de prueba). */
    public static boolean enVivo() {
        return "live".equalsIgnoreCase(String.valueOf(ConexionBD.configuracion("PAYPAL_MODO", "paypal.modo")).strip());
    }

    private static String base() {
        String prueba = System.getProperty("sige.paypal.base"); // solo pruebas automáticas (servidor simulado)
        if (prueba != null && !prueba.isBlank()) {
            return prueba.strip();
        }
        return enVivo() ? "https://api-m.paypal.com" : "https://api-m.sandbox.paypal.com";
    }

    private String token() throws IOException {
        String credencial = Base64.getEncoder().encodeToString((idCliente().strip() + ":" + secreto().strip()).getBytes(StandardCharsets.UTF_8));
        HttpRequest rq = HttpRequest.newBuilder(URI.create(base() + "/v1/oauth2/token")).timeout(Duration.ofSeconds(20))
                .header("Authorization", "Basic " + credencial).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials")).build();
        String cuerpo = enviar(rq);
        return PayPalJson.tokenAcceso(cuerpo).orElseThrow(() -> new IOException("PayPal no entregó un token de acceso."));
    }

    /** Crea la orden y devuelve dónde aprobarla. {@code referencia} hace la llamada idempotente. */
    public PayPalJson.Orden crearOrden(PagoPlan pago, String referencia, String retorno, String cancelar) throws IOException {
        String cuerpo = PayPalJson.cuerpoOrden(pago.montoTexto(), pago.descripcion(), referencia, retorno, cancelar);
        HttpRequest rq = HttpRequest.newBuilder(URI.create(base() + "/v2/checkout/orders")).timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + token()).header("Content-Type", "application/json")
                .header("PayPal-Request-Id", referencia).POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build();
        return PayPalJson.orden(enviar(rq)).orElseThrow(() -> new IOException("PayPal no devolvió el enlace de pago."));
    }

    /** Captura la orden aprobada. Si ya estaba capturada, consulta su estado actual. */
    public PayPalJson.Captura capturar(String idOrden) throws IOException {
        String access = token();
        HttpRequest rq = HttpRequest.newBuilder(URI.create(base() + "/v2/checkout/orders/" + idOrden + "/capture"))
                .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + access).header("Content-Type", "application/json")
                .header("PayPal-Request-Id", "cap-" + idOrden).POST(HttpRequest.BodyPublishers.ofString("{}")).build();
        String cuerpo;
        try {
            cuerpo = enviar(rq);
        } catch (RespuestaPayPal e) {
            if (!"ORDER_ALREADY_CAPTURED".equals(PayPalJson.nombreError(e.cuerpo))) {
                throw e;
            }
            HttpRequest get = HttpRequest.newBuilder(URI.create(base() + "/v2/checkout/orders/" + idOrden))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + access).GET().build();
            cuerpo = enviar(get);
        }
        return PayPalJson.captura(cuerpo).orElseThrow(() -> new IOException("Respuesta de PayPal no reconocida."));
    }

    /** Error HTTP de PayPal; el mensaje no incluye claves ni datos de la persona. */
    static final class RespuestaPayPal extends IOException {
        private static final long serialVersionUID = 1L;
        final transient String cuerpo;

        RespuestaPayPal(int codigo, String cuerpo) {
            super("PayPal respondió HTTP " + codigo + " " + PayPalJson.nombreError(cuerpo));
            this.cuerpo = cuerpo;
        }
    }

    private String enviar(HttpRequest rq) throws IOException {
        try {
            HttpResponse<String> r = http.send(rq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (r.statusCode() / 100 != 2) {
                throw new RespuestaPayPal(r.statusCode(), r.body());
            }
            return r.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Conexión con PayPal interrumpida.", e);
        }
    }
}
