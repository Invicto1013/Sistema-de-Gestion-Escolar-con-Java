package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import com.unev.sige.model.CentroEducativo;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Crea la base local en memoria (H2, modo MySQL) con el esquema completo y usa DAOs reales encima. */
class ModoLocalTest {

    private static Path carpeta;

    @BeforeAll
    static void preparar() throws Exception {
        carpeta = Files.createTempDirectory("sige-local");
        Files.writeString(carpeta.resolve("config.properties"), "db.mode=local\n");
        System.setProperty("sige.config.dir", carpeta.toString());
        System.setProperty("sige.local.url", "jdbc:h2:mem:sigetest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;"
                + "CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1;NON_KEYWORDS=KEY,VALUE,YEAR,USER,MONTH,DAY,HOUR,MINUTE,SECOND");
        ConexionBD.recargar();
    }

    @AfterAll
    static void limpiar() throws Exception {
        ConexionBD.cerrar();
        System.clearProperty("sige.config.dir");
        System.clearProperty("sige.local.url");
        Files.deleteIfExists(carpeta.resolve("config.properties"));
        ConexionBD.recargar();
    }

    @Test
    void elModoLocalSeDetectaYEstaConfigurado() {
        assertTrue(ConexionBD.modoLocal());
        assertTrue(ConexionBD.estaConfigurada());
    }

    @Test
    void elEsquemaCompletoSeCreaSinErrores() throws Exception {
        try (Connection c = ConexionBD.obtener()) {
            // obtener() ya creó el esquema; una segunda pasada no debe repetir nada.
            assertTrue(ModoLocal.inicializar(c).isEmpty());
        }
        try (Connection c = ConexionBD.obtener(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
            assertTrue(rs.next());
            assertTrue(rs.getInt(1) >= 4, "deben existir las cuentas de demostración");
        }
    }

    @Test
    void elEsquemaNoDejaSentenciasConError() throws Exception {
        try (Connection c = DriverManager.getConnection(System.getProperty("sige.local.url").replace("sigetest", "sigeverif"))) {
            List<String> errores = ModoLocal.inicializar(c);
            assertTrue(errores.isEmpty(), "Sentencias que H2 no acepta:\n" + String.join("\n", errores));
        }
    }

    @Test
    void losDaosFuncionanSobreLaBaseLocal() throws Exception {
        assertFalse(new CentroDAO().listarResumen().isEmpty());
        assertTrue(new UsuarioDAO().buscarPorCorreo("admin@sige.edu.do").isPresent());
        new SuscripcionDAO().usuariosActivos();
    }
}
