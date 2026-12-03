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

    /** Clases de las mejoras recientes: si faltaran en el classpath, tampoco estarían en el JAR. */
    private static final List<String> CLASES_CLAVE = List.of(
            "com.unev.sige.model.ReglasPorRol", "com.unev.sige.model.CatalogoMejorasRol", "com.unev.sige.model.CalculadorNotaNecesaria",
            "com.unev.sige.model.CalculadorCuadroHonor", "com.unev.sige.model.ValidadorChoqueHorario",
            "com.unev.sige.model.ValidadorPromocionEstudiante", "com.unev.sige.model.ConversorNotas", "com.unev.sige.web.AccesoQr",
            "com.unev.sige.web.PlanesWeb", "com.unev.sige.web.CompresionWeb", "com.unev.sige.web.InfoVersion", "com.unev.sige.web.RobotsTxt",
            "com.unev.sige.model.CitasBiblicas", "com.unev.sige.web.CitasBiblicasWeb",
            "com.unev.sige.model.AsistenteVirtual", "com.unev.sige.web.AsistenteWeb", "com.unev.sige.controller.AsistenteDialogo", "com.unev.sige.data.MigracionesBD");

    @Test
    void lasMejorasRecientesEstanEnElClasspath() throws Exception {
        for (String c : CLASES_CLAVE) assertNotNull(Class.forName(c), c);
    }

    @Test
    void elScriptDeEmpaquetadoVerificaLasMejorasRecientes() throws Exception {
        String bat = Files.readString(Path.of("empaquetar.bat"));
        for (String c : CLASES_CLAVE) {
            assertTrue(bat.contains(c.replace('.', '/') + ".class"), "empaquetar.bat no verifica " + c);
        }
    }

    @Test
    void laVersionVisibleTieneSusNovedadesYSuRegistroDeCambios() throws Exception {
        String v = com.unev.sige.model.AcercaDe.VERSION;
        assertTrue(Files.exists(Path.of("docs", "NOVEDADES_v" + v + ".md")), "falta docs/NOVEDADES_v" + v + ".md (lo cita el workflow de release)");
        assertTrue(Files.readString(Path.of("docs", "change-log.md")).contains("| v" + v + " |"), "change-log sin la fila v" + v);
    }
}
