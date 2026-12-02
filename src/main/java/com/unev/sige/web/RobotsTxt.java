package com.unev.sige.web;

/** Contenido de {@code /robots.txt}: solo las páginas públicas se pueden indexar; el resto es privado. */
final class RobotsTxt {

    private RobotsTxt() { }

    static String cuerpo() {
        return "User-agent: *\n"
                + "Allow: /$\n"
                + "Allow: /acerca\n"
                + "Allow: /acceso-qr\n"
                + "Disallow: /\n";
    }
}
