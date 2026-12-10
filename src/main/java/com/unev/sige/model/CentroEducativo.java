package com.unev.sige.model;

import java.util.regex.Pattern;

/**
 * Un centro del catálogo. {@link #nuevo} valida y normaliza lo que escribe el usuario; el resto de campos
 * (id, activo) los pone la base de datos.
 */
public record CentroEducativo(int id, String codigo, String nombre, TipoCentro tipo, String provincia,
                              String direccion, String telefono, boolean activo) {

    /** Código del centro que reciben las cuentas existentes y las que no tienen asignación. */
    public static final String CODIGO_PRINCIPAL = "PRINCIPAL";

    private static final Pattern CODIGO = Pattern.compile("[A-Z0-9][A-Z0-9-]{1,19}");
    private static final Pattern TELEFONO = Pattern.compile("[0-9+() .-]{7,20}");

    public boolean esPrincipal() { return CODIGO_PRINCIPAL.equals(codigo); }

    /** Solo administración y dirección gestionan el catálogo. */
    public static boolean puedeGestionar(Rol rol) { return rol == Rol.ADMIN || rol == Rol.DIRECTOR; }

    /** @throws IllegalArgumentException con un mensaje para el usuario si algún dato no es válido. */
    public static CentroEducativo nuevo(String codigo, String nombre, String tipo, String provincia,
                                        String direccion, String telefono) {
        String cod = limpio(codigo).toUpperCase(java.util.Locale.ROOT).replace(' ', '-');
        if (!CODIGO.matcher(cod).matches()) {
            throw new IllegalArgumentException("El código debe tener de 2 a 20 letras, números o guiones (ej. LIC-001).");
        }
        String nom = limpio(nombre);
        if (nom.length() < 3 || nom.length() > 120) {
            throw new IllegalArgumentException("El nombre del centro debe tener entre 3 y 120 caracteres.");
        }
        TipoCentro t = TipoCentro.desde(tipo);
        String prov = opcional(provincia, 60, "La provincia");
        String dir = opcional(direccion, 200, "La dirección");
        String tel = limpio(telefono);
        if (!tel.isEmpty() && !TELEFONO.matcher(tel).matches()) {
            throw new IllegalArgumentException("El teléfono solo admite números, +, paréntesis, espacios y guiones (7 a 20 caracteres).");
        }
        return new CentroEducativo(0, cod, nom, t, prov, dir, tel.isEmpty() ? null : tel, true);
    }

    private static String limpio(String s) { return s == null ? "" : s.strip().replaceAll("\\s+", " "); }

    private static String opcional(String s, int max, String que) {
        String v = limpio(s);
        if (v.length() > max) throw new IllegalArgumentException(que + " admite hasta " + max + " caracteres.");
        return v.isEmpty() ? null : v;
    }
}
