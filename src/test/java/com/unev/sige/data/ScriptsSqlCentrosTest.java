package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ScriptsSqlCentrosTest {

    private static String leer(String n) throws Exception {
        return Files.readString(Path.of("sql", n), StandardCharsets.UTF_8);
    }

    @Test
    void laFaseEsRepetibleYNoBorra() throws Exception {
        String s = leer("fase_centros_educativos.sql");
        assertTrue(s.contains("CREATE TABLE IF NOT EXISTS centros_educativos"));
        assertTrue(s.contains("CREATE TABLE IF NOT EXISTS usuario_centro"));
        assertTrue(s.contains("WHERE NOT EXISTS"), "el centro principal no debe duplicarse");
        assertTrue(s.contains("INSERT IGNORE INTO usuario_centro"));
        assertFalse(s.toUpperCase().contains("DROP TABLE"));
        assertFalse(s.toUpperCase().contains("ALTER TABLE"), "no toca tablas existentes");
    }

    @Test
    void estaEnElIndiceYEnElEsquemaCompleto() throws Exception {
        assertTrue(MigracionesBD.scriptsEmpaquetados().contains("fase_centros_educativos.sql"));
        assertTrue(leer("sige_completo.sql").contains("CREATE TABLE IF NOT EXISTS usuario_centro"));
    }
}
