package com.unev.sige.model;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lógica pura del aviso de actualización: compara versiones y lee la respuesta de GitHub
 * ({@code /releases/latest}). No usa red ni pantalla, así que se prueba sin ellas.
 */
public final class Actualizaciones {

    /** Una versión publicada más nueva que la instalada. */
    public record Nueva(String version, String paginaRelease, String descarga) { }

    private static final Pattern TAG = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]{1,40})\"");
    private static final Pattern BORRADOR = Pattern.compile("\"(draft|prerelease)\"\\s*:\\s*true");
    private static final Pattern VERSION = Pattern.compile("^v?(\\d{1,4})\\.(\\d{1,4})\\.(\\d{1,4})$");

    private Actualizaciones() { }

    /** Dirección de la API de GitHub con la última versión publicada. */
    public static String urlApi() {
        return AcercaDe.REPOSITORIO.replace("https://github.com/", "https://api.github.com/repos/") + "/releases/latest";
    }

    /** true si {@code remota} es estrictamente mayor que {@code actual}; cualquier valor ilegible da false. */
    public static boolean esMasNueva(String actual, String remota) {
        int[] a = partes(actual);
        int[] r = partes(remota);
        if (a == null || r == null) return false;
        for (int i = 0; i < 3; i++) {
            if (r[i] != a[i]) return r[i] > a[i];
        }
        return false;
    }

    private static int[] partes(String v) {
        if (v == null) return null;
        Matcher m = VERSION.matcher(v.strip());
        if (!m.matches()) return null;
        return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
    }

    /** Sistema operativo del paquete: windows, macos o linux. */
    public static String sistema(String osName) {
        String o = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        if (o.contains("win")) return "windows";
        if (o.contains("mac") || o.contains("darwin")) return "macos";
        return "linux";
    }

    /** Dirección directa del .zip del Release para ese sistema (la nomenclatura la fija release.yml). */
    public static String urlDescarga(String tag, String sistema) {
        return AcercaDe.REPOSITORIO + "/releases/download/" + tag + "/sige-" + tag + "-" + sistema + ".zip";
    }

    /**
     * Interpreta la respuesta de GitHub. Vacío si no hay etiqueta válida, si es borrador o preliminar, o si no es
     * más nueva que {@code actual}.
     */
    public static Optional<Nueva> analizar(String json, String actual, String osName) {
        if (json == null || BORRADOR.matcher(json).find()) return Optional.empty();
        Matcher m = TAG.matcher(json);
        if (!m.find()) return Optional.empty();
        String tag = m.group(1).strip();
        if (!esMasNueva(actual, tag)) return Optional.empty();
        String limpia = tag.startsWith("v") ? tag.substring(1) : tag;
        return Optional.of(new Nueva(limpia, AcercaDe.REPOSITORIO + "/releases/tag/" + tag, urlDescarga(tag, sistema(osName))));
    }
}
