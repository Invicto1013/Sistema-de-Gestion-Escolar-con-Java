package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Dos bases H2 en memoria: una hace de «nube» y otra de equipo local, con el mismo esquema y datos de partida. */
class SincronizadorTest {

    private static final String OPC = ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1"
            + ";NON_KEYWORDS=KEY,VALUE,YEAR,USER,MONTH,DAY,HOUR,MINUTE,SECOND";
    private static int contador;

    private Connection nube;
    private Connection local;
    private String nombreNube;
    private String nombreLocal;

    @BeforeEach
    void abrir() throws Exception {
        int n = ++contador;
        nombreNube = "sync_nube_" + n;
        nombreLocal = "sync_local_" + n;
        nube = DriverManager.getConnection("jdbc:h2:mem:" + nombreNube + OPC, "sa", "");
        local = DriverManager.getConnection("jdbc:h2:mem:" + nombreLocal + OPC, "sa", "");
        assertTrue(ModoLocal.inicializar(nube).isEmpty());
        assertTrue(ModoLocal.inicializar(local).isEmpty());
        // el equipo parte de lo que hay en la nube
        Sincronizador.descargar(nube, local, true);
    }

    @AfterEach
    void cerrar() throws Exception {
        try (Statement st = nube.createStatement()) { st.execute("SHUTDOWN"); }
        try (Statement st = local.createStatement()) { st.execute("SHUTDOWN"); }
        nube.close();
        local.close();
    }

    private static int contar(Connection c, String sql) throws Exception {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void ejecutar(Connection c, String sql) throws Exception {
        try (Statement st = c.createStatement()) { st.executeUpdate(sql); }
    }

    private static double nota(Connection c, int detalle) throws Exception {
        try (PreparedStatement ps = c.prepareStatement("SELECT nota_final FROM calificaciones WHERE id_detalle_inscripcion = ?")) {
            ps.setInt(1, detalle);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getDouble(1); }
        }
    }

    @Test
    void descargarCopiaLosDatosYDejaElContadorListo() throws Exception {
        assertEquals(contar(nube, "SELECT COUNT(*) FROM usuarios"), contar(local, "SELECT COUNT(*) FROM usuarios"));
        assertTrue(Sincronizador.tieneBase(local));
        assertEquals(0, Sincronizador.pendientes(local));
        // un alta local no choca con los ids copiados
        ejecutar(local, "INSERT INTO asignaturas (codigo_asignatura, nombre, creditos) VALUES ('LOC-1', 'Local', 3)");
        assertEquals(1, contar(local, "SELECT COUNT(*) FROM asignaturas WHERE codigo_asignatura = 'LOC-1'"));
    }

    @Test
    void unaNotaCambiadaSoloEnElEquipoSeEnviaYRecalculaElPromedio() throws Exception {
        ejecutar(local, "UPDATE calificaciones SET nota_final = 77, nota_examen_final = 80 WHERE id_detalle_inscripcion = 2");
        ejecutar(local, "UPDATE detalle_inscripciones SET estado_materia = 'Aprobada' WHERE id_detalle_inscripcion = 2");
        assertEquals(1, Sincronizador.pendientes(local));
        Sincronizador.ResultadoSubida r = Sincronizador.subir(nube, local);
        assertEquals(1, r.notasActualizadas());
        assertTrue(r.conflictos().isEmpty(), r.conflictos().toString());
        assertEquals(77.0, nota(nube, 2), 0.001);
        assertEquals(0, Sincronizador.pendientes(local));
        assertEquals(0, Sincronizador.subir(nube, local).enviados(), "una segunda subida no repite nada");
        assertTrue(contar(nube, "SELECT COUNT(*) FROM auditoria WHERE accion = 'NOTA_SINCRONIZADA'") >= 1);
        try (Statement st = nube.createStatement(); ResultSet rs = st.executeQuery("SELECT promedio_academico FROM estudiantes WHERE id_estudiante = 3")) {
            rs.next();
            assertEquals(77.0, rs.getDouble(1), 0.001);
        }
    }

    @Test
    void siLaNubeTambienCambioLaMismaFilaEsConflictoYNoSeToca() throws Exception {
        ejecutar(local, "UPDATE calificaciones SET nota_final = 61 WHERE id_detalle_inscripcion = 2");
        ejecutar(nube, "UPDATE calificaciones SET nota_final = 99 WHERE id_detalle_inscripcion = 2");
        Sincronizador.ResultadoSubida r = Sincronizador.subir(nube, local);
        assertEquals(0, r.enviados());
        assertEquals(1, r.conflictos().size());
        assertEquals(99.0, nota(nube, 2), 0.001, "la nube conserva su valor");
        assertEquals(1, Sincronizador.pendientes(local), "el cambio local sigue pendiente");
    }

    @Test
    void unaAsistenciaNuevaSeEnvia() throws Exception {
        ejecutar(local, "INSERT INTO asistencias (id_detalle_inscripcion, fecha, presente, observacion) VALUES (2, '2026-12-01', 0, 'Tardanza')");
        Sincronizador.ResultadoSubida r = Sincronizador.subir(nube, local);
        assertEquals(1, r.asistenciasNuevas());
        assertEquals(1, contar(nube, "SELECT COUNT(*) FROM asistencias WHERE fecha = '2026-12-01' AND presente = 0"));
        assertEquals(0, Sincronizador.subir(nube, local).enviados());
    }

    @Test
    void unaNotaDeUnPeriodoCerradoEnLaNubeNoSeEnvia() throws Exception {
        ejecutar(nube, "MERGE INTO periodos_lectivos (nombre, estado) KEY (nombre) VALUES ('2026-1', 'CERRADO')");
        ejecutar(local, "UPDATE calificaciones SET nota_final = 55 WHERE id_detalle_inscripcion = 2");
        Sincronizador.ResultadoSubida r = Sincronizador.subir(nube, local);
        assertEquals(0, r.enviados());
        assertEquals(1, r.omitidos().size());
        assertTrue(r.omitidos().get(0).contains("cerrado"));
        assertNotEquals(55.0, nota(nube, 2), 0.001);
    }

    @Test
    void descargarNoPisaCambiosSinEnviar() throws Exception {
        ejecutar(local, "UPDATE calificaciones SET nota_final = 50 WHERE id_detalle_inscripcion = 2");
        assertThrows(IllegalStateException.class, () -> Sincronizador.descargar(nube, local, false));
        assertEquals(50.0, nota(local, 2), 0.001, "lo local sigue intacto");
        Sincronizador.descargar(nube, local, true);
        assertNotEquals(50.0, nota(local, 2), 0.001, "forzar sí reemplaza");
    }

    @Test
    void laNormalizacionIgualaNumerosYBooleanos() {
        assertEquals(Sincronizador.normalizar("85.0", java.sql.Types.DOUBLE), Sincronizador.normalizar("85", java.sql.Types.DOUBLE));
        assertEquals("1", Sincronizador.normalizar("true", java.sql.Types.BIT));
        assertEquals("0", Sincronizador.normalizar("false", java.sql.Types.BOOLEAN));
        assertEquals("texto", Sincronizador.normalizar("texto", java.sql.Types.VARCHAR));
    }
}
