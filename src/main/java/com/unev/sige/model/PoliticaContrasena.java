package com.unev.sige.model;

import java.nio.charset.StandardCharsets;

/**
 * Reglas de contraseña de todo el sistema (registro, cambio de contraseña y alta de profesores).
 * Un solo lugar para que pantalla y base de datos apliquen exactamente la misma regla.
 */
public final class PoliticaContrasena {

    public static final int LONGITUD_MINIMA = 8;

    /** BCrypt solo usa los primeros 72 bytes: una clave más larga se recortaría en silencio. */
    public static final int BYTES_MAXIMOS = 72;

    public static final String REQUISITOS =
            "Mínimo " + LONGITUD_MINIMA + " caracteres, con al menos una letra y un número. No uses claves muy comunes (como password1).";

    /** Claves de uso masivo que se prueban primero en cualquier ataque (en minúsculas y sin espacios). */
    private static final java.util.Set<String> COMUNES = java.util.Set.of(
            "password1", "password12", "password123", "contrasena1", "contrasena12", "contrasena123", "contraseña1", "contraseña123",
            "qwerty123", "qwertyui1", "abcd1234", "abc12345", "admin123", "admin1234", "a1234567", "1234abcd", "1q2w3e4r", "iloveyou1",
            "12345678a", "123456789a", "bienvenido1", "bienvenido123");

    private PoliticaContrasena() {
    }

    /**
     * @return el mensaje del primer requisito que no se cumple, o null si la contraseña es aceptable
     */
    public static String validar(String contrasena) {
        if (contrasena == null || contrasena.length() < LONGITUD_MINIMA) {
            return "La contraseña debe tener al menos " + LONGITUD_MINIMA + " caracteres.";
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS) {
            return "La contraseña es demasiado larga (máximo " + BYTES_MAXIMOS + " bytes).";
        }
        if (COMUNES.contains(contrasena.trim().toLowerCase(java.util.Locale.ROOT))) {
            return "Esa contraseña es demasiado común. Elige otra que no sea fácil de adivinar.";
        }
        boolean letra = contrasena.chars().anyMatch(Character::isLetter);
        boolean numero = contrasena.chars().anyMatch(Character::isDigit);
        if (!letra || !numero) {
            return "La contraseña debe incluir al menos una letra y un número.";
        }
        return null;
    }
}
