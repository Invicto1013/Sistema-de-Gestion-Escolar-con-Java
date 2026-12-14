package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.*;

import com.unev.sige.model.Rol;
import com.unev.sige.model.SuscripcionCentro;
import org.junit.jupiter.api.Test;

class PlanesWebTest {

    private static final SuscripcionCentro ACTUAL = new SuscripcionCentro("ESTANDAR", "24/11/2026 09:00", "Elian Castro");

    @Test
    void adminVeBotonesDeCambioPeroNoEnElPlanActual() {
        String h = PlanesWeb.pagina(Rol.ADMIN, ACTUAL, 120, "tok", null);
        assertTrue(h.contains("name='plan' value='ESENCIAL'"));
        assertTrue(h.contains("name='plan' value='INSTITUCIONAL'"));
        assertFalse(h.contains("name='plan' value='ESTANDAR'"));
        assertTrue(h.contains("value='tok'"));
        assertTrue(h.contains("Plan actual"));
        assertTrue(h.contains("120</strong> usuarios activos de 600"));
        assertTrue(h.contains("role='progressbar'"));
    }

    @Test
    void direccionSoloConsulta() {
        String h = PlanesWeb.pagina(Rol.DIRECTOR, ACTUAL, 10, "tok", null);
        assertFalse(h.contains("<form"));
        assertTrue(h.contains("Solo la administración puede cambiar el plan."));
    }

    @Test
    void sinTablasAvisaYNoFalla() {
        String h = PlanesWeb.pagina(Rol.ADMIN, null, -1, "tok", null);
        assertTrue(h.contains("sql/fase_planes_servicio.sql"));
        assertTrue(h.contains("Cambiar a Estándar"));
    }

    @Test
    void escapaElAvisoYMarcaExceso() {
        String h = PlanesWeb.pagina(Rol.ADMIN, new SuscripcionCentro("ESENCIAL", "x", "y"), 400, "t", "<script>alert(1)</script>");
        assertFalse(h.contains("<script>"));
        assertTrue(h.contains("plan-exceso"));
        assertTrue(h.contains("Excede el límite del plan"));
    }

    @Test
    void muestraLosPreciosEnDolares() {
        String h = PlanesWeb.pagina(Rol.ADMIN, ACTUAL, 10, "t", null);
        assertTrue(h.contains("<span>US$</span> 70"));
        assertFalse(h.contains("RD$"));
    }

    @Test
    void conPagosActivosElAdminVeElBotonDePayPalYLosMeses() {
        PlanesWeb.PagosVista v = new PlanesWeb.PagosVista(true, false, "13/01/2027",
                java.util.List.of(new com.unev.sige.model.PagoRegistro("ESTANDAR", 1, "70.00", "COMPLETADO", "13/12/2026 16:00")));
        String h = PlanesWeb.pagina(Rol.ADMIN, ACTUAL, 120, "tok", null, v);
        assertTrue(h.contains("action='/planes-pagar'"));
        assertTrue(h.contains("name='meses'"));
        assertTrue(h.contains("1 mes · US$ 70"));
        assertTrue(h.contains("12 meses · US$ 840"));
        assertTrue(h.contains("Renovar con PayPal"));
        assertTrue(h.contains("modo de <strong>prueba</strong>"));
        assertTrue(h.contains("Pagado hasta el <strong>13/01/2027</strong>"));
        assertTrue(h.contains("Pagos recientes"));
        assertFalse(h.contains("action='/planes'"), "con pagos activos el cambio pasa por el pago");
    }

    @Test
    void sinPagosActivosNoHayBotonDePayPal() {
        String h = PlanesWeb.pagina(Rol.ADMIN, ACTUAL, 120, "tok", null);
        assertFalse(h.contains("/planes-pagar"));
    }

    @Test
    void direccionNoVeBotonesDePago() {
        String h = PlanesWeb.pagina(Rol.DIRECTOR, ACTUAL, 10, "tok", null, new PlanesWeb.PagosVista(true, true, null, java.util.List.of()));
        assertFalse(h.contains("/planes-pagar"));
        assertFalse(h.contains("modo de <strong>prueba</strong>"));
    }

    @Test
    void muestraLaAlertaDeVencimiento() {
        PlanesWeb.PagosVista v = new PlanesWeb.PagosVista(true, true, "20/12/2026", java.util.List.of(), "El plan pagado vence en 6 días.");
        String h = PlanesWeb.pagina(Rol.DIRECTOR, ACTUAL, 10, "tok", null, v);
        assertTrue(h.contains("role='alert'>El plan pagado vence en 6 días."));
    }
}
