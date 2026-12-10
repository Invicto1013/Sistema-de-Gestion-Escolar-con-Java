package com.unev.sige.model;

/** Clases de centro educativo que acepta el catálogo. */
public enum TipoCentro {
    ESCUELA("Escuela"),
    LICEO("Liceo"),
    POLITECNICO("Politécnico");

    private final String etiqueta;

    TipoCentro(String etiqueta) { this.etiqueta = etiqueta; }

    public String etiqueta() { return etiqueta; }

    /** Acepta el código («LICEO») o la etiqueta («Politécnico»), sin importar mayúsculas ni tildes. */
    public static TipoCentro desde(String texto) {
        if (texto != null) {
            String t = java.text.Normalizer.normalize(texto.strip(), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            for (TipoCentro tipo : values()) {
                if (tipo.name().equalsIgnoreCase(t)) return tipo;
            }
        }
        throw new IllegalArgumentException("Elige un tipo de centro: escuela, liceo o politécnico.");
    }
}
