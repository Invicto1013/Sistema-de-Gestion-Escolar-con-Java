package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class MejorasGeneralesTest {

    @Test
    void lasCincoHerramientasSeVenSegunElRolYFuncionanConSusValoresIniciales() {
        for (String id : List.of("reparto-grupos", "tiempo-evacuacion", "peso-mochila", "tiempo-traslado", "consumo-papel")) {
            HerramientaEscolar h = CatalogoHerramientas.buscar(id).orElseThrow(() -> new AssertionError("falta " + id));
            var r = h.ejecutar(h.valoresIniciales());
            assertTrue(r.exito(), id + " -> " + r.texto());
            assertTrue(h.visiblePara(Rol.ADMIN), id);
        }
        assertTrue(CatalogoHerramientas.buscar("peso-mochila").orElseThrow().visiblePara(Rol.ESTUDIANTE));
        assertTrue(CatalogoHerramientas.buscar("peso-mochila").orElseThrow().visiblePara(Rol.PADRE));
        assertFalse(CatalogoHerramientas.buscar("peso-mochila").orElseThrow().visiblePara(Rol.PROFESOR));
        assertTrue(CatalogoHerramientas.buscar("consumo-papel").orElseThrow().visiblePara(Rol.SECRETARIA));
        assertFalse(CatalogoHerramientas.buscar("consumo-papel").orElseThrow().visiblePara(Rol.ESTUDIANTE));
    }

    @Test
    void repartoEnGruposQuedaParejo() {
        String t = ReglasPorRol.General.repartoEnGrupos(47, 12); // 4 grupos: 12,12,12,11
        assertTrue(t.contains("Grupos necesarios: 4") && t.contains("Grupo 1: 12") && t.contains("Grupo 4: 11"), t);
        assertTrue(ReglasPorRol.General.repartoEnGrupos(10, 12).contains("Grupos necesarios: 1"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.repartoEnGrupos(0, 12));
    }

    @Test
    void tiempoDeEvacuacion() {
        String t = ReglasPorRol.General.tiempoDeEvacuacion(420, 4, 60); // 1.75 min
        assertTrue(t.contains("unos 1.75 min") && t.contains("dentro de lo esperable"), t);
        assertTrue(ReglasPorRol.General.tiempoDeEvacuacion(900, 1, 60).contains("Supera los 3 minutos"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.tiempoDeEvacuacion(10, 0, 60));
    }

    @Test
    void pesoDeMochila() {
        assertTrue(ReglasPorRol.General.pesoDeMochila(40, 3).contains("7.5 %") && ReglasPorRol.General.pesoDeMochila(40, 3).contains("dentro de lo recomendado"));
        String t = ReglasPorRol.General.pesoDeMochila(40, 6);
        assertTrue(t.contains("15.0 %") && t.contains("por 2.0 kg"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.pesoDeMochila(0, 3));
    }

    @Test
    void tiempoDeTraslado() {
        String t = ReglasPorRol.General.tiempoDeTraslado(LocalTime.of(7, 45), 35, 60, 10); // sale 07:00, despierta 06:00
        assertTrue(t.contains("Salir de casa a las 07:00") && t.contains("Despertarse a las 06:00"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.tiempoDeTraslado(LocalTime.of(7, 45), 0, 60, 10));
    }

    @Test
    void consumoDePapel() {
        String t = ReglasPorRol.General.consumoDePapel(800, 20, 500, new BigDecimal("380")); // 16000 hojas = 32 resmas
        assertTrue(t.contains("Hojas al mes: 16000") && t.contains("Resmas necesarias: 32") && t.contains("RD$ 12,160.00") && t.contains("RD$ 121,600.00"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.consumoDePapel(800, 40, 500, BigDecimal.ONE));
        assertEquals(101, CatalogoHerramientas.todas().size());
    }
}
