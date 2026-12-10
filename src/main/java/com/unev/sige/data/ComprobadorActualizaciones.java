package com.unev.sige.data;

import com.unev.sige.model.AcercaDe;
import com.unev.sige.model.Actualizaciones;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

/** Consulta en GitHub si hay una versión publicada más nueva. Nunca lanza: sin red o con error devuelve vacío. */
public final class ComprobadorActualizaciones {

    private ComprobadorActualizaciones() { }

    /** Se desactiva con {@code SIGE_ACTUALIZACIONES=false} (o {@code actualizaciones=false} en config.properties). */
    public static boolean habilitado() {
        String v = ConexionBD.configuracion("SIGE_ACTUALIZACIONES", "actualizaciones");
        return v == null || !"false".equalsIgnoreCase(v.strip());
    }

    public static Optional<Actualizaciones.Nueva> buscar() {
        if (!habilitado()) return Optional.empty();
        try {
            HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest peticion = HttpRequest.newBuilder(URI.create(Actualizaciones.urlApi()))
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "SIGE/" + AcercaDe.VERSION)
                    .GET().build();
            HttpResponse<String> r = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() != 200) return Optional.empty();
            return Actualizaciones.analizar(r.body(), AcercaDe.VERSION, System.getProperty("os.name"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
