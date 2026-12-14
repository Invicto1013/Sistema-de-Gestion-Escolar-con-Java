package com.unev.sige.data;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Arma y lee el JSON de la API de PayPal (Orders v2). Sin estado y sin red: se prueba sola. */
public final class PayPalJson {

    /** Orden creada: su id y la dirección de PayPal donde la persona aprueba el pago. */
    public record Orden(String id, String urlAprobacion) { }

    /** Resultado de capturar una orden. Los campos pueden ser null si PayPal no los devolvió. */
    public record Captura(String estado, String idCaptura, String moneda, BigDecimal valor) {
        public boolean completada() {
            return "COMPLETED".equals(estado) && idCaptura != null && moneda != null && valor != null;
        }
    }

    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([A-Za-z0-9_-]{5,64})\"");
    private static final Pattern ESTADO = Pattern.compile("\"status\"\\s*:\\s*\"([A-Z_]+)\"");
    private static final Pattern ENLACE = Pattern.compile("\\{[^{}]*\"rel\"\\s*:\\s*\"(?:approve|payer-action)\"[^{}]*\\}");
    private static final Pattern HREF = Pattern.compile("\"href\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern MONTO = Pattern.compile("\"amount\"\\s*:\\s*\\{([^{}]*)\\}");
    private static final Pattern MONEDA = Pattern.compile("\"currency_code\"\\s*:\\s*\"([A-Z]{3})\"");
    private static final Pattern VALOR = Pattern.compile("\"value\"\\s*:\\s*\"([0-9]+(?:\\.[0-9]+)?)\"");
    private static final Pattern TOKEN = Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]{10,4096})\"");
    private static final Pattern NOMBRE_ERROR = Pattern.compile("\"name\"\\s*:\\s*\"([A-Z_]+)\"");
    private static final Pattern PAYPAL = Pattern.compile("https://(www\\.)?(sandbox\\.)?paypal\\.com/[^\\s\"]*");

    private PayPalJson() { }

    public static String esc(String t) {
        StringBuilder b = new StringBuilder();
        for (char c : (t == null ? "" : t).toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (c < 0x20) {
                        b.append(String.format("\\u%04x", (int) c));
                    } else {
                        b.append(c);
                    }
                }
            }
        }
        return b.toString();
    }

    /** Cuerpo para crear una orden de pago inmediato en dólares. */
    public static String cuerpoOrden(String monto, String descripcion, String referencia, String retorno, String cancelar) {
        return "{\"intent\":\"CAPTURE\",\"purchase_units\":[{\"reference_id\":\"" + esc(referencia)
                + "\",\"description\":\"" + esc(descripcion)
                + "\",\"amount\":{\"currency_code\":\"USD\",\"value\":\"" + esc(monto) + "\"}}],"
                + "\"payment_source\":{\"paypal\":{\"experience_context\":{\"brand_name\":\"SIGE\","
                + "\"user_action\":\"PAY_NOW\",\"shipping_preference\":\"NO_SHIPPING\","
                + "\"return_url\":\"" + esc(retorno) + "\",\"cancel_url\":\"" + esc(cancelar) + "\"}}}}";
    }

    /** Orden creada. Solo acepta enlaces de aprobación que apunten a paypal.com (evita redirecciones a otros sitios). */
    public static Optional<Orden> orden(String json) {
        if (json == null) {
            return Optional.empty();
        }
        Matcher id = ID.matcher(json);
        Matcher enlace = ENLACE.matcher(json);
        if (!id.find() || !enlace.find()) {
            return Optional.empty();
        }
        Matcher href = HREF.matcher(enlace.group());
        if (!href.find() || !PAYPAL.matcher(href.group(1)).matches()) {
            return Optional.empty();
        }
        return Optional.of(new Orden(id.group(1), href.group(1)));
    }

    /** Respuesta de captura (o de consultar la orden). Vacío si no trae ni estado. */
    public static Optional<Captura> captura(String json) {
        if (json == null) {
            return Optional.empty();
        }
        Matcher top = ESTADO.matcher(json);
        if (!top.find()) {
            return Optional.empty();
        }
        String estado = top.group(1);
        int i = json.indexOf("\"captures\"");
        if (i < 0) {
            return Optional.of(new Captura(estado, null, null, null));
        }
        String resto = json.substring(i);
        Matcher id = ID.matcher(resto);
        Matcher st = ESTADO.matcher(resto);
        Matcher monto = MONTO.matcher(resto);
        String idCaptura = id.find() ? id.group(1) : null;
        if (st.find()) {
            estado = st.group(1);
        }
        String moneda = null;
        BigDecimal valor = null;
        if (monto.find()) {
            Matcher m = MONEDA.matcher(monto.group(1));
            Matcher v = VALOR.matcher(monto.group(1));
            moneda = m.find() ? m.group(1) : null;
            valor = v.find() ? new BigDecimal(v.group(1)) : null;
        }
        return Optional.of(new Captura(estado, idCaptura, moneda, valor));
    }

    public static Optional<String> tokenAcceso(String json) {
        if (json == null) {
            return Optional.empty();
        }
        Matcher m = TOKEN.matcher(json);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    /** Nombre del error de PayPal (por ejemplo ORDER_ALREADY_CAPTURED), o vacío. */
    public static String nombreError(String json) {
        if (json == null) {
            return "";
        }
        Matcher m = NOMBRE_ERROR.matcher(json);
        return m.find() ? m.group(1) : "";
    }
}
