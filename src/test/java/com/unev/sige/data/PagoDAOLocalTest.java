package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import com.unev.sige.model.PagoPlan;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Prueba el cobro de punta a punta contra la base local en memoria (H2), sin llamar a PayPal. */
class PagoDAOLocalTest {

    private static Path carpeta;

    @BeforeAll
    static void preparar() throws Exception {
        carpeta = Files.createTempDirectory("sige-pagos");
        Files.writeString(carpeta.resolve("config.properties"), "db.mode=local\n");
        System.setProperty("sige.config.dir", carpeta.toString());
        System.setProperty("sige.local.url", "jdbc:h2:mem:sigepagos;MODE=MySQL;DATABASE_TO_LOWER=TRUE;"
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

    private static PayPalJson.Captura captura(String valor, String estado) {
        return new PayPalJson.Captura(estado, "CAP123456", "USD", new BigDecimal(valor));
    }

    @Test
    void unPagoCompletadoActivaElPlanUnaSolaVez() throws Exception {
        PagoDAO dao = new PagoDAO();
        PagoPlan pago = PagoPlan.de("INSTITUCIONAL", "1");
        dao.registrarOrden("ORDEN-AAA-1", pago, 1);
        assertFalse(dao.yaCompletada("ORDEN-AAA-1", 1));
        assertEquals(PagoDAO.Resultado.COMPLETADO, dao.completar("ORDEN-AAA-1", 1, captura("100.00", "COMPLETED")));
        assertTrue(dao.yaCompletada("ORDEN-AAA-1", 1));
        assertEquals("INSTITUCIONAL", new SuscripcionDAO().actual().orElseThrow().codigoPlan());
        assertEquals(PagoDAO.Resultado.YA_PROCESADO, dao.completar("ORDEN-AAA-1", 1, captura("100.00", "COMPLETED")));
        assertTrue(dao.pagadoHasta().isPresent());
        assertEquals(1, dao.recientes(5).stream().filter(r -> "COMPLETADO".equals(r.estado())).count());
    }

    @Test
    void unMontoDistintoNoActivaElPlan() throws Exception {
        PagoDAO dao = new PagoDAO();
        dao.registrarOrden("ORDEN-BBB-2", PagoPlan.de("ESENCIAL", "12"), 1);
        assertEquals(PagoDAO.Resultado.MONTO_NO_COINCIDE, dao.completar("ORDEN-BBB-2", 1, captura("1.00", "COMPLETED")));
        assertFalse(dao.yaCompletada("ORDEN-BBB-2", 1));
    }

    @Test
    void otraPersonaOUnaOrdenAjenaNoSeAceptan() throws Exception {
        PagoDAO dao = new PagoDAO();
        dao.registrarOrden("ORDEN-CCC-3", PagoPlan.de("ESENCIAL", "1"), 1);
        assertEquals(PagoDAO.Resultado.NO_ENCONTRADO, dao.completar("ORDEN-CCC-3", 2, captura("30.00", "COMPLETED")));
        assertEquals(PagoDAO.Resultado.NO_ENCONTRADO, dao.completar("NO-EXISTE-9", 1, captura("30.00", "COMPLETED")));
    }

    @Test
    void sinCapturaCompletadaNoSeCobra() throws Exception {
        PagoDAO dao = new PagoDAO();
        dao.registrarOrden("ORDEN-DDD-4", PagoPlan.de("ESENCIAL", "1"), 1);
        assertEquals(PagoDAO.Resultado.NO_COMPLETADO, dao.completar("ORDEN-DDD-4", 1, captura("30.00", "PENDING")));
        assertEquals(PagoDAO.Resultado.NO_COMPLETADO, dao.completar("ORDEN-DDD-4", 1, null));
    }
}
