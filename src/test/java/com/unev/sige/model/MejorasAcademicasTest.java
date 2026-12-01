package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MejorasAcademicasTest {

    // ---- Nota necesaria ----
    @Test
    void laNotaNecesariaSeCalculaConLosPesosDeLaEscala() {
        var r = CalculadorNotaNecesaria.calcular(72, 65); // 21.6 + 19.5 = 41.1 -> falta 28.9 / 0.4 = 72.25
        assertEquals(CalculadorNotaNecesaria.Situacion.POSIBLE, r.situacion());
        assertEquals(72.25, r.notaNecesaria(), 0.001);
        assertEquals(81.1, r.maximoPosible(), 0.001);
    }

    @Test
    void conParcialesPerfectosAunHaceFaltaElFinal() {
        // Los parciales pesan 60 %: con 100 y 100 acumula 60 y necesita 25 en el final para llegar a 70.
        var r = CalculadorNotaNecesaria.calcular(100, 100);
        assertEquals(CalculadorNotaNecesaria.Situacion.POSIBLE, r.situacion());
        assertEquals(25.0, r.notaNecesaria(), 0.001);
    }

    @Test
    void siNoAlcanzaEsImposible() {
        var r = CalculadorNotaNecesaria.calcular(20, 20);
        assertEquals(CalculadorNotaNecesaria.Situacion.IMPOSIBLE, r.situacion());
        assertTrue(r.notaNecesaria() > 100);
    }

    @Test
    void lasNotasFueraDeRangoSeRechazan() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorNotaNecesaria.calcular(101, 50));
        assertThrows(IllegalArgumentException.class, () -> CalculadorNotaNecesaria.calcular(50, -1));
    }

    // ---- Cuadro de honor ----
    private static CalculadorCuadroHonor.Aspirante a(String n, String p, int f) {
        return new CalculadorCuadroHonor.Aspirante(n, new BigDecimal(p), f);
    }

    @Test
    void elCuadroDeHonorOrdenaYComparteElPuestoEnEmpates() {
        var r = CalculadorCuadroHonor.calcular(List.of(a("Ana", "96.5", 0), a("Luis", "94", 1), a("María", "96.5", 0), a("José", "88", 0)),
                new BigDecimal("90"), 0, 3);
        assertEquals(2, r.cuadro().size());
        assertEquals(1, r.cuadro().get(0).puesto());
        assertEquals(1, r.cuadro().get(1).puesto());
        assertEquals("Ana", r.cuadro().get(0).nombre());
        assertEquals(2, r.sinMeritos());
        assertEquals(4, r.evaluados());
    }

    @Test
    void elCuadroRespetaLosCuposSalvoEmpatesEnElUltimo() {
        var r = CalculadorCuadroHonor.calcular(List.of(a("A", "99", 0), a("B", "95", 0), a("C", "95", 0), a("D", "91", 0)),
                new BigDecimal("90"), 0, 2);
        assertEquals(3, r.cuadro().size());
        assertEquals(2, r.cuadro().get(2).puesto());
    }

    @Test
    void elCuadroValidaLosDatos() {
        assertThrows(IllegalArgumentException.class, () -> CalculadorCuadroHonor.calcular(List.of(), BigDecimal.TEN, 0, 3));
        assertThrows(IllegalArgumentException.class, () -> CalculadorCuadroHonor.calcular(List.of(a("A", "101", 0)), BigDecimal.TEN, 0, 3));
        assertThrows(IllegalArgumentException.class, () -> CalculadorCuadroHonor.calcular(List.of(a("A", "90", 0)), BigDecimal.TEN, 0, 0));
    }

    // ---- Choque de horarios ----
    @Test
    void losBloquesSolapadosChocan() {
        var r = ValidadorChoqueHorario.evaluar(LocalTime.of(8, 0), LocalTime.of(8, 45), LocalTime.of(8, 30), LocalTime.of(9, 15));
        assertTrue(r.choca());
        assertEquals(15, r.minutosEnConflicto());
    }

    @Test
    void unBloqueQueEmpiezaCuandoTerminaElOtroNoChoca() {
        assertFalse(ValidadorChoqueHorario.evaluar(LocalTime.of(8, 0), LocalTime.of(8, 45), LocalTime.of(8, 45), LocalTime.of(9, 30)).choca());
    }

    @Test
    void unBloqueDentroDeOtroChocaPorSuDuracion() {
        var r = ValidadorChoqueHorario.evaluar(LocalTime.of(8, 0), LocalTime.of(10, 0), LocalTime.of(9, 0), LocalTime.of(9, 30));
        assertEquals(30, r.minutosEnConflicto());
    }

    @Test
    void losBloquesInvertidosSeRechazan() {
        assertThrows(IllegalArgumentException.class, () ->
                ValidadorChoqueHorario.evaluar(LocalTime.of(9, 0), LocalTime.of(8, 0), LocalTime.of(8, 0), LocalTime.of(9, 0)));
    }

    // ---- Promoción ----
    @Test
    void sinReprobadasYConAsistenciaSePromueve() {
        assertEquals(ValidadorPromocionEstudiante.Situacion.PROMOVIDO, ValidadorPromocionEstudiante.evaluar(10, 0, 92, 85).situacion());
    }

    @Test
    void conUnaOHastaDosReprobadasVaARecuperacion() {
        assertEquals(ValidadorPromocionEstudiante.Situacion.RECUPERACION, ValidadorPromocionEstudiante.evaluar(10, 1, 92, 78).situacion());
        assertEquals(ValidadorPromocionEstudiante.Situacion.RECUPERACION, ValidadorPromocionEstudiante.evaluar(10, 2, 92, 72).situacion());
        assertEquals(ValidadorPromocionEstudiante.Situacion.NO_PROMOVIDO, ValidadorPromocionEstudiante.evaluar(10, 3, 92, 72).situacion());
    }

    @Test
    void laAsistenciaBajaImpideLaPromocion() {
        assertEquals(ValidadorPromocionEstudiante.Situacion.NO_PROMOVIDO, ValidadorPromocionEstudiante.evaluar(10, 0, 74.9, 95).situacion());
        assertEquals(ValidadorPromocionEstudiante.Situacion.PROMOVIDO, ValidadorPromocionEstudiante.evaluar(10, 0, 75, 95).situacion());
    }

    @Test
    void conTodoAprobadoPeroPromedioBajoVaARecuperacion() {
        assertEquals(ValidadorPromocionEstudiante.Situacion.RECUPERACION, ValidadorPromocionEstudiante.evaluar(10, 0, 90, 65).situacion());
    }

    @Test
    void laPromocionValidaLosDatos() {
        assertThrows(IllegalArgumentException.class, () -> ValidadorPromocionEstudiante.evaluar(0, 0, 90, 80));
        assertThrows(IllegalArgumentException.class, () -> ValidadorPromocionEstudiante.evaluar(5, 6, 90, 80));
        assertThrows(IllegalArgumentException.class, () -> ValidadorPromocionEstudiante.evaluar(5, 1, 101, 80));
    }

    // ---- Conversión ----
    @Test
    void laConversionUsaLaEscalaDelProyecto() {
        assertEquals(4.0, ConversorNotas.puntos(90));
        assertEquals(3.0, ConversorNotas.puntos(89.9));
        assertEquals(2.0, ConversorNotas.puntos(70));
        assertEquals(1.0, ConversorNotas.puntos(60));
        assertEquals(0.0, ConversorNotas.puntos(59.9));
        assertEquals(2.25, ConversorNotas.promedioPuntos(List.of(95.0, 84.0, 71.0, 58.0)), 0.0001);
    }

    @Test
    void laConversionRechazaNotasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> ConversorNotas.puntos(100.1));
        assertThrows(IllegalArgumentException.class, () -> ConversorNotas.promedioPuntos(List.of()));
    }

    // ---- Catálogo ----
    @Test
    void lasCincoHerramientasEstanEnElCatalogoYFuncionanConSusValoresIniciales() {
        for (String id : List.of("nota-necesaria", "cuadro-honor", "choque-horarios", "promocion-estudiante", "conversion-notas")) {
            HerramientaEscolar h = CatalogoHerramientas.buscar(id).orElseThrow();
            assertTrue(h.ejecutar(h.valoresIniciales()).exito(), id);
            assertEquals("Académico", h.grupo());
        }
    }

    @Test
    void elCuadroDeHonorNoGuardaLosNombresDeEstudiantes() {
        assertTrue(CatalogoHerramientas.noSeGuarda("cuadro-honor", "estudiantes"));
        assertFalse(CatalogoHerramientas.noSeGuarda("cuadro-honor", "minimo"));
    }

    @Test
    void lasHerramientasNuevasReportanDatosInvalidosSinExcepcion() {
        HerramientaEscolar h = CatalogoHerramientas.buscar("cuadro-honor").orElseThrow();
        Map<String, String> v = new LinkedHashMap<>(h.valoresIniciales());
        v.put("estudiantes", "solo-nombre");
        assertFalse(h.ejecutar(v).exito());
        HerramientaEscolar c = CatalogoHerramientas.buscar("conversion-notas").orElseThrow();
        v = new LinkedHashMap<>(c.valoresIniciales());
        v.put("notas", "90, abc");
        assertFalse(c.ejecutar(v).exito());
    }

    @Test
    void elFormularioDeNotaNecesariaMuestraElResultado() {
        HerramientaEscolar h = CatalogoHerramientas.buscar("nota-necesaria").orElseThrow();
        var r = h.ejecutar(h.valoresIniciales());
        assertTrue(r.texto().contains("72.25"), r.texto());
    }
}
