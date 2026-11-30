package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Garantiza que lo que se añade al proyecto llega al ejecutable (JAR). */
class EmpaquetadoTest {

    @Test
    void cadaScriptDelIndiceExisteEnSqlYEnElClasspath() throws Exception {
        List<String> nombres = MigracionesBD.scriptsEmpaquetados();
        assertFalse(nombres.isEmpty(), "migraciones.txt no debe estar vacío");
        for (String n : nombres) {
            assertTrue(Files.exists(Path.of("sql", n)), "falta sql/" + n);
            assertNotNull(MigracionesBD.class.getResource("/sql/" + n), "no está en el classpath: " + n);
            assertEquals(Files.readString(Path.of("sql", n)).replace("\r\n", "\n"),
                    MigracionesBD.leerScript(n).replace("\r\n", "\n"), "copia distinta: " + n);
        }
    }

    @Test
    void todaFaseNuevaEstaEnElIndice() throws Exception {
        List<String> nombres = MigracionesBD.scriptsEmpaquetados();
        try (var lista = Files.list(Path.of("sql"))) {
            lista.map(p -> p.getFileName().toString())
                    .filter(n -> n.startsWith("fase") && n.endsWith(".sql"))
                    // fase_registro_aprobacion es ajuste manual previo, fuera del índice por decisión del proyecto
                    .filter(n -> !n.equals("fase_registro_aprobacion.sql"))
                    .forEach(n -> assertTrue(nombres.contains(n), n + " existe en sql/ pero no está en migraciones.txt"));
        }
    }

    @Test
    void elPomEmpaquetaLosScripts() throws Exception {
        String pom = Files.readString(Path.of("pom.xml"));
        assertTrue(pom.contains("<targetPath>sql</targetPath>"));
        assertTrue(pom.contains("fase*.sql"));
    }
}
