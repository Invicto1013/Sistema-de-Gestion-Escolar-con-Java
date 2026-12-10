package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.*;

import com.unev.sige.model.CentroEducativo;
import com.unev.sige.model.ResumenCentro;
import com.unev.sige.model.TipoCentro;
import com.unev.sige.model.UsuarioCentro;
import java.util.List;
import org.junit.jupiter.api.Test;

class CentrosWebTest {

    private static final ResumenCentro PRINCIPAL = new ResumenCentro(
            new CentroEducativo(1, "PRINCIPAL", "Centro principal", TipoCentro.ESCUELA, null, null, null, true), 3, 4, 20, 15);
    private static final ResumenCentro LICEO = new ResumenCentro(
            new CentroEducativo(2, "LIC-001", "Liceo <b>Duarte</b>", TipoCentro.LICEO, "Santiago", null, null, true), 0, 0, 0, 0);

    @Test
    void muestraCentrosConteosYFormularios() {
        String h = CentrosWeb.pagina(List.of(PRINCIPAL, LICEO), List.of(new UsuarioCentro(7, "Ana Pérez", "PROFESOR", 1, "Centro principal")), "tok", null);
        assertTrue(h.contains("Centro principal"));
        assertTrue(h.contains("<td>20</td>"));
        assertTrue(h.contains("action='/centros'"));
        assertTrue(h.contains("action='/centros-asignar'"));
        assertTrue(h.contains("value='tok'"));
        assertTrue(h.contains("<option value='LICEO'>Liceo</option>"));
        assertTrue(h.contains("<option value='POLITECNICO'>Politécnico</option>"));
    }

    @Test
    void elPrincipalNoSePuedeDesactivarYLosDemasSi() {
        String h = CentrosWeb.pagina(List.of(PRINCIPAL, LICEO), List.of(), "t", null);
        assertEquals(1, h.split("action='/centros-estado'", -1).length - 1);
        assertTrue(h.contains("name='id' value='2'"));
        assertFalse(h.contains("name='id' value='1'"));
    }

    @Test
    void escapaTextoDeUsuarioYAvisos() {
        String h = CentrosWeb.pagina(List.of(LICEO), List.of(), "t", "<script>x</script>");
        assertFalse(h.contains("<b>Duarte"));
        assertFalse(h.contains("<script>x"));
        assertTrue(h.contains("&lt;b&gt;Duarte"));
    }

    @Test
    void sinTablaPideEjecutarElScript() {
        String h = CentrosWeb.pagina(null, null, "t", null);
        assertTrue(h.contains("sql/fase_centros_educativos.sql"));
        assertFalse(h.contains("<form"));
    }

    @Test
    void losLimitesDelFormularioDeCentros() {
        assertEquals(120, LimitesCampos.maximo("/centros", "nombre"));
        assertEquals(20, LimitesCampos.maximo("/centros", "codigo"));
        assertEquals(50, LimitesCampos.maximo("/login", "nombre"));
    }
}
