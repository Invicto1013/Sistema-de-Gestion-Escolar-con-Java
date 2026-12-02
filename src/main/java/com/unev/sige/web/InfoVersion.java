package com.unev.sige.web;

import com.unev.sige.model.AcercaDe;

/** Cuerpo JSON de {@code /version}: sirve para comprobar qué versión quedó desplegada. No incluye datos sensibles. */
final class InfoVersion {

    private InfoVersion() { }

    static String json(long segundosActivo) {
        return "{\"nombre\":\"" + escapar(AcercaDe.NOMBRE) + "\",\"version\":\"" + escapar(AcercaDe.VERSION)
                + "\",\"java\":\"" + escapar(System.getProperty("java.specification.version", "?"))
                + "\",\"segundosActivo\":" + Math.max(0, segundosActivo) + "}";
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
