package com.unev.sige.web;

import java.util.regex.Pattern;

/**
 * Página «Entrar con QR»: muestra un código QR que lleva a la web de SIGE para que cualquiera lo escanee
 * con el teléfono. El QR solo contiene la dirección del sitio; nunca sesiones ni claves, así que quien
 * escanea debe iniciar sesión como siempre.
 */
public final class AccesoQr {
    public static final String RUTA = "/acceso-qr";

    private static final Pattern HOST = Pattern.compile("[A-Za-z0-9]([A-Za-z0-9.-]{0,251}[A-Za-z0-9])?(:\\d{1,5})?");
    private static final Pattern URL_PUBLICA = Pattern.compile("https?://[A-Za-z0-9]([A-Za-z0-9.-]{0,251}[A-Za-z0-9])?(:\\d{1,5})?(/[A-Za-z0-9._~/-]*)?");

    private AccesoQr() { }

    /**
     * Dirección base del sitio. Prefiere la configurada por el administrador (SIGE_URL_PUBLICA); si no hay,
     * usa el encabezado Host de la petición solo cuando tiene forma válida. Devuelve null si no hay una confiable.
     */
    public static String urlBase(String configurada, String host, boolean https) {
        if (configurada != null && !configurada.isBlank()) {
            String c = configurada.strip();
            while (c.endsWith("/")) {
                c = c.substring(0, c.length() - 1);
            }
            return URL_PUBLICA.matcher(c).matches() ? c : null;
        }
        if (host == null || !HOST.matcher(host.strip()).matches()) {
            return null;
        }
        return (https ? "https://" : "http://") + host.strip();
    }

    /** true si la dirección apunta a esta misma máquina: el teléfono no podría abrirla. */
    public static boolean esLocal(String url) {
        if (url == null) {
            return true;
        }
        String h = url.replaceFirst("^https?://", "").replaceFirst("[/:].*$", "").toLowerCase(java.util.Locale.ROOT);
        return h.equals("localhost") || h.startsWith("127.") || h.equals("0.0.0.0") || h.equals("::1");
    }

    /** Enlace para la pantalla de inicio de sesión. */
    public static String enlace() {
        return "<p class='hint'><a class='text-link inline-link' href='" + RUTA + "'>Entrar con un código QR</a></p>";
    }

    /** Contenido de la página. {@code qrDatos} es la imagen (data URI) del QR; vacío si no se pudo generar. */
    public static String cuerpo(String url, String qrDatos) {
        StringBuilder sb = new StringBuilder("<div class='page-heading'><div><div class='eyebrow'>ACCESO RÁPIDO</div>"
                + "<h1>Entrar con un código QR</h1>"
                + "<p>Escanea el código con la cámara de tu teléfono para abrir SIGE. Después inicia sesión con tu correo y contraseña.</p></div></div>");
        if (url == null || qrDatos == null || qrDatos.isBlank()) {
            return sb.append("<div class='alert'>No se pudo determinar la dirección pública del sitio. "
                    + "El administrador debe definir la variable <b>SIGE_URL_PUBLICA</b> (por ejemplo https://mi-sige.onrender.com).</div>").toString();
        }
        sb.append("<section class='card qr-acceso' style='text-align:center'><img alt='Código QR para abrir SIGE' src='").append(qrDatos)
                .append("' width='260' height='260' style='max-width:100%;height:auto;background:#fff;padding:12px;border-radius:12px'>")
                .append("<p><a class='text-link' href='").append(esc(url)).append("'>").append(esc(url)).append("</a></p>")
                .append("<p class='hint'>Este código solo abre la página; no contiene claves ni sesiones.</p>");
        if (esLocal(url)) {
            sb.append("<div class='alert'>Esta dirección es local (localhost): un teléfono no podrá abrirla. "
                    + "Entra desde la dirección pública o define SIGE_URL_PUBLICA.</div>");
        }
        return sb.append("<p><button class='primary' type='button' onclick='window.print()'>Imprimir</button></p></section>").toString();
    }

    private static String esc(String t) {
        return AcercaWeb.esc(t);
    }
}
