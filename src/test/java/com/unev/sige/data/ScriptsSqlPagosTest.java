package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ScriptsSqlPagosTest {

    @Test
    void laFaseEsRepetibleYNoBorra() throws Exception {
        String s = Files.readString(Path.of("sql", "fase_pagos.sql"), StandardCharsets.UTF_8);
        assertTrue(s.contains("CREATE TABLE IF NOT EXISTS pagos_suscripcion"));
        assertTrue(s.contains("UNIQUE KEY uk_pago_orden"), "una orden no puede registrarse dos veces");
        assertFalse(s.toUpperCase().contains("DROP TABLE"));
        assertFalse(s.toUpperCase().contains("ALTER TABLE"));
    }

    @Test
    void estaEnElIndiceYEnElEsquemaCompleto() throws Exception {
        assertTrue(MigracionesBD.scriptsEmpaquetados().contains("fase_pagos.sql"));
        assertTrue(Files.readString(Path.of("sql", "sige_completo.sql"), StandardCharsets.UTF_8)
                .contains("CREATE TABLE IF NOT EXISTS pagos_suscripcion"));
    }
}
