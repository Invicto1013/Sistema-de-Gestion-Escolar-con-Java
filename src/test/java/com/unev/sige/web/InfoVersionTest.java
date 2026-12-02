package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unev.sige.model.AcercaDe;
import org.junit.jupiter.api.Test;

class InfoVersionTest {

    @Test
    void laVersionPublicadaEsLaDeAcercaDe() {
        String j = InfoVersion.json(125);
        assertTrue(j.contains("\"version\":\"" + AcercaDe.VERSION + "\""), j);
        assertTrue(j.contains("\"nombre\":\"" + AcercaDe.NOMBRE + "\"") && j.contains("\"segundosActivo\":125"), j);
        assertTrue(j.startsWith("{") && j.endsWith("}"));
    }

    @Test
    void elTiempoActivoNuncaEsNegativoYNoSeExponenSecretos() {
        assertTrue(InfoVersion.json(-5).contains("\"segundosActivo\":0"));
        String j = InfoVersion.json(1).toLowerCase();
        assertFalse(j.contains("password") || j.contains("jdbc") || j.contains("token"));
    }

    @Test
    void robotsSoloDejaIndexarLoPublico() {
        String r = RobotsTxt.cuerpo();
        assertTrue(r.contains("User-agent: *") && r.contains("Disallow: /\n") && r.contains("Allow: /acerca"));
        assertFalse(r.contains("Allow: /herramientas") || r.contains("Allow: /perfil"));
        assertEquals(r, RobotsTxt.cuerpo());
    }
}
