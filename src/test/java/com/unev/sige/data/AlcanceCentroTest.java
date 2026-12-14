package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import com.unev.sige.model.Rol;
import com.unev.sige.model.Usuario;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Dos centros en la base local de pruebas: cada rol ve solo lo de su centro; ADMIN ve todo. */
class AlcanceCentroTest {

    private static Path carpeta;
    private static int centroB;

    @BeforeAll
    static void preparar() throws Exception {
        carpeta = Files.createTempDirectory("sige-alcance");
        Files.writeString(carpeta.resolve("config.properties"), "db.mode=local\n");
        System.setProperty("sige.config.dir", carpeta.toString());
        System.setProperty("sige.local.url", "jdbc:h2:mem:sigealcance;MODE=MySQL;DATABASE_TO_LOWER=TRUE;"
                + "CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1;NON_KEYWORDS=KEY,VALUE,YEAR,USER,MONTH,DAY,HOUR,MINUTE,SECOND");
        ConexionBD.recargar();
        try (Connection c = ConexionBD.obtener(); Statement st = c.createStatement()) {
            st.executeUpdate("INSERT INTO centros_educativos (codigo, nombre, tipo) VALUES ('LICEO-B', 'Liceo B', 'LICEO')");
            try (ResultSet rs = st.executeQuery("SELECT id_centro FROM centros_educativos WHERE codigo = 'LICEO-B'")) {
                rs.next();
                centroB = rs.getInt(1);
            }
            // estudiante 3 y padre 4 pasan al Liceo B; el resto queda en el Centro principal
            st.executeUpdate("MERGE INTO usuario_centro (id_usuario, id_centro) KEY (id_usuario) VALUES (3, " + centroB + ")");
            st.executeUpdate("MERGE INTO usuario_centro (id_usuario, id_centro) KEY (id_usuario) VALUES (4, " + centroB + ")");
        }
    }

    @AfterAll
    static void limpiar() throws Exception {
        AlcanceCentro.fijarGlobal(null);
        ConexionBD.cerrar();
        System.clearProperty("sige.config.dir");
        System.clearProperty("sige.local.url");
        Files.deleteIfExists(carpeta.resolve("config.properties"));
        ConexionBD.recargar();
    }

    @AfterEach
    void sinAlcance() {
        AlcanceCentro.fijarGlobal(null);
        AlcanceCentro.limpiarHilo();
    }

    private static Set<Integer> ids(java.util.List<Usuario> l) {
        return l.stream().map(Usuario::getId).collect(Collectors.toSet());
    }

    @Test
    void sinAlcanceSeVeTodo() throws Exception {
        assertTrue(ids(new UsuarioDAO().listarTodos()).containsAll(Set.of(1, 2, 3, 4)));
    }

    @Test
    void conAlcanceDeLiceoBSoloSeVenSusPersonas() throws Exception {
        AlcanceCentro.fijarParaHilo(centroB);
        assertEquals(Set.of(3, 4), ids(new UsuarioDAO().listarTodos()));
        assertEquals(Set.of(3, 4), ids(new UsuarioDAO().buscarTodos("", "", "")));
        assertEquals(1, new UsuarioDAO().listarEstudiantes().size());
        assertTrue(new UsuarioDAO().listarProfesores().isEmpty());
        assertEquals(1, new VinculacionDAO().listarPadres().size());
        assertEquals(1, new VinculacionDAO().listarVinculos().size());
        assertTrue(new SeccionDAO().listarTodas().isEmpty(), "la sección es del profesor del Centro principal");
        assertFalse(new BoletaDAO().listarParaAdministrador(3).isEmpty());
    }

    @Test
    void conAlcanceDelCentroPrincipalNoSeVeLoDelLiceoB() throws Exception {
        int principal;
        try (Connection c = ConexionBD.obtener(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_centro FROM centros_educativos WHERE codigo = 'PRINCIPAL'")) {
            rs.next();
            principal = rs.getInt(1);
        }
        AlcanceCentro.fijarParaHilo(principal);
        Set<Integer> v = ids(new UsuarioDAO().listarTodos());
        assertTrue(v.contains(1) && v.contains(2));
        assertFalse(v.contains(3) || v.contains(4));
        assertTrue(new UsuarioDAO().listarEstudiantes().isEmpty());
        assertTrue(new VinculacionDAO().listarVinculos().isEmpty());
        assertEquals(1, new SeccionDAO().listarTodas().size());
        assertTrue(new BoletaDAO().listarParaAdministrador(3).isEmpty(), "la boleta de un estudiante de otro centro no se entrega");
    }

    @Test
    void elAlcanceSeCalculaPorRol() {
        assertNull(AlcanceCentro.paraUsuario(new Usuario(1, "A", "A", "a@x", null, Rol.ADMIN)), "ADMIN ve todos los centros");
        assertEquals(centroB, AlcanceCentro.paraUsuario(new Usuario(3, "E", "E", "e@x", null, Rol.ESTUDIANTE)));
        assertNotNull(AlcanceCentro.paraUsuario(new Usuario(2, "P", "P", "p@x", null, Rol.PROFESOR)));
        assertNotEquals(centroB, AlcanceCentro.paraUsuario(new Usuario(2, "P", "P", "p@x", null, Rol.PROFESOR)));
        assertNull(AlcanceCentro.paraUsuario(null));
    }

    @Test
    void elFiltroEsVacioSinAlcanceYUsaElCentroConAlcance() {
        assertEquals("", AlcanceCentro.filtro("u.id_usuario"));
        AlcanceCentro.fijarGlobal(7);
        assertTrue(AlcanceCentro.filtro("u.id_usuario").contains("= 7"));
        assertTrue(AlcanceCentro.filtro("u.id_usuario").contains("u.id_usuario"));
    }

    private static int principal() throws Exception {
        try (Connection c = ConexionBD.obtener(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_centro FROM centros_educativos WHERE codigo = 'PRINCIPAL'")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test
    void elPanelSeParteEntreCentros() throws Exception {
        long todo = new DashboardDAO().cargar(Rol.DIRECTOR, 1).indicadores().inscripciones();
        AlcanceCentro.fijarParaHilo(centroB);
        long b = new DashboardDAO().cargar(Rol.DIRECTOR, 1).indicadores().inscripciones();
        AlcanceCentro.fijarParaHilo(principal());
        long p = new DashboardDAO().cargar(Rol.DIRECTOR, 1).indicadores().inscripciones();
        assertEquals(todo, b + p);
        AlcanceCentro.fijarParaHilo(centroB);
        assertNotNull(new DashboardDAO().cargar(Rol.PROFESOR, 2));
    }

    @Test
    void laAuditoriaYLosListadosFiltranPorCentro() throws Exception {
        int todo = new AuditoriaDAO().contar(AuditoriaDAO.Filtro.vacio());
        AlcanceCentro.fijarParaHilo(centroB);
        int b = new AuditoriaDAO().contar(AuditoriaDAO.Filtro.vacio());
        AlcanceCentro.fijarParaHilo(principal());
        int p = new AuditoriaDAO().contar(AuditoriaDAO.Filtro.vacio());
        assertEquals(todo, b + p);
        assertNotNull(new ObservacionConductaDAO().listarTodas());
        assertNotNull(new AsistenciaDAO().listarPorSeccionYFecha(1, java.time.LocalDate.now()));
    }

    @Test
    void noSePuedeActuarSobreUnaPersonaDeOtroCentro() throws Exception {
        AlcanceCentro.fijarParaHilo(principal());
        try (Connection c = ConexionBD.obtener()) {
            assertThrows(PermisoDenegadoException.class, () -> AlcanceCentro.exigir(c, 3));
            AlcanceCentro.exigir(c, 2);
        }
        assertThrows(InscripcionInvalidaException.class, () -> new InscripcionDAO().inscribir(3, 1, "2026-2027", 1));
        AlcanceCentro.fijarParaHilo(null);
        try (Connection c = ConexionBD.obtener()) {
            AlcanceCentro.exigir(c, 3);
        }
    }

    @Test
    void losAnunciosSeParteEntreCentros() throws Exception {
        int todo = new AnuncioDAO().listarTodos().size();
        AlcanceCentro.fijarParaHilo(centroB);
        int b = new AnuncioDAO().listarTodos().size();
        assertNotNull(new AnuncioDAO().listarParaUsuario(Rol.ESTUDIANTE));
        new AnuncioDAO().cambiarEstado(-1, true);
        new AnuncioDAO().eliminar(-1);
        AlcanceCentro.fijarParaHilo(principal());
        int p = new AnuncioDAO().listarTodos().size();
        assertEquals(todo, b + p);
        assertNotNull(new CalificacionDAO().listarPorSeccion(1));
    }
}
