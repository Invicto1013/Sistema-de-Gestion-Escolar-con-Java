package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** El nombre visible es «SIGE Education RD»; los identificadores técnicos (SIGE-…) no cambian. */
class MarcaVisibleTest {

    @Test
    void elNombreVisibleEsElElegido() {
        assertEquals("SIGE Education RD", AcercaDe.NOMBRE);
        assertTrue(AcercaDe.NOMBRE.startsWith(AcercaDe.NOMBRE_CORTO));
        assertTrue(AcercaDe.NOMBRE_CORTO.length() < AcercaDe.NOMBRE.length());
    }

    @Test
    void losCodigosTecnicosConservanSuPrefijo() {
        assertTrue(IdentificadorEscolar.generarCue(2026, 1).startsWith("SIGE-"));
    }

    @Test
    void laPantallaDeInicioYElLogoUsanElNombre() throws Exception {
        for (String ruta : new String[] {"/com/unev/sige/view/login.fxml", "/com/unev/sige/web/logo.svg"}) {
            try (var in = MarcaVisibleTest.class.getResourceAsStream(ruta)) {
                String t = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                assertTrue(t.contains("SIGE Education RD"), ruta);
            }
        }
    }
}
