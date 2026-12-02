package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MejorasPorRolTest {

    private static final List<String> IDS_PROFESOR = List.of("ritmo-correccion", "distribucion-notas", "ajuste-notas", "reparto-clase", "nota-ponderada");
    private static final List<String> IDS_ESTUDIANTE = List.of("plan-estudio", "cuenta-regresiva", "faltas-permitidas", "meta-promedio", "sesiones-estudio");
    private static final List<String> IDS_PADRE = List.of("presupuesto-familiar", "calendario-cuotas", "ahorro-utiles", "sueno-escolar", "tiempo-tareas");
    private static final List<String> IDS_DIRECTOR = List.of("ocupacion-aulas", "relacion-estudiantes-docente", "punto-equilibrio", "dias-lectivos", "cobertura-horas");
    private static final List<String> IDS_SECRETARIA = List.of("espera-fila", "expediente-completo", "agenda-citas", "cuadre-caja", "vencimientos");

    private static void visiblesSoloPara(List<String> ids, Rol rol, Rol... tambien) {
        java.util.Set<Rol> permitidos = java.util.EnumSet.of(rol, Rol.ADMIN);
        permitidos.addAll(java.util.Arrays.asList(tambien));
        for (String id : ids) {
            HerramientaEscolar h = CatalogoHerramientas.buscar(id).orElseThrow(() -> new AssertionError("falta " + id));
            for (Rol r : Rol.values()) assertEquals(permitidos.contains(r), h.visiblePara(r), id + " para " + r);
            assertTrue(h.ejecutar(h.valoresIniciales()).exito(), id + " -> " + h.ejecutar(h.valoresIniciales()).texto());
        }
    }

    @Test
    void cadaRolTieneSusCincoMejoras() {
        visiblesSoloPara(IDS_PROFESOR, Rol.PROFESOR, Rol.DIRECTOR);
        visiblesSoloPara(IDS_ESTUDIANTE, Rol.ESTUDIANTE, Rol.PADRE);
        visiblesSoloPara(IDS_PADRE, Rol.PADRE);
        visiblesSoloPara(IDS_DIRECTOR, Rol.DIRECTOR);
        visiblesSoloPara(IDS_SECRETARIA, Rol.SECRETARIA);
    }

    // ---- Profesor ----
    @Test
    void ritmoDeCorreccion() {
        String t = ReglasPorRol.Profesor.ritmoCorreccion(60, 6, 5, 1.5); // 6 h en 5 días = 1.2 h/día
        assertTrue(t.contains("6.0 h") && t.contains("1.2 h por día") && t.contains("Cabe"), t);
        assertTrue(ReglasPorRol.Profesor.ritmoCorreccion(60, 6, 2, 1.5).contains("No cabe"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.ritmoCorreccion(0, 6, 5, 1));
    }

    @Test
    void distribucionDeNotas() {
        String t = ReglasPorRol.Profesor.distribucion(List.of("100", "80", "60"));
        assertTrue(t.contains("Promedio: 80.0") && t.contains("Mediana: 80.0") && t.contains("2 de 3"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.distribucion(List.of("101")));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.distribucion(List.of()));
    }

    @Test
    void ajusteDeNotasTienetope() {
        String t = ReglasPorRol.Profesor.ajusteDeNotas(List.of("98", "66"), 5); // 100 y 71
        assertTrue(t.contains("después: 85.5") && t.contains("Aprobados antes: 1 → después: 2"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.ajusteDeNotas(List.of("50"), 31));
    }

    @Test
    void repartoDeClase() {
        assertTrue(ReglasPorRol.Profesor.repartoDeClase(90, 10, 40, 40, 10).contains("Desarrollo: 36.0 min"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.repartoDeClase(90, 10, 40, 40, 20));
    }

    @Test
    void notaPonderada() {
        String t = ReglasPorRol.Profesor.notaPonderada(List.of("Examen;80;50", "Tareas;100;50"));
        assertTrue(t.contains("Nota final: 90.0"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.notaPonderada(List.of("Examen;80;50")));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Profesor.notaPonderada(List.of("Examen;80")));
    }

    // ---- Estudiante ----
    @Test
    void planDeEstudioProporcional() {
        String t = ReglasPorRol.Estudiante.planDeEstudio(List.of("Mate;4", "Arte;1"), 10);
        assertTrue(t.contains("Mate: 8.0 h") && t.contains("Arte: 2.0 h"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Estudiante.planDeEstudio(List.of("Mate;6"), 10));
    }

    @Test
    void cuentaRegresivaOrdenada() {
        LocalDate hoy = LocalDate.of(2026, 12, 1);
        String t = ReglasPorRol.Estudiante.cuentaRegresiva(hoy, List.of("B;2026-12-10", "A;2026-12-02", "C;2026-11-29", "D;2026-12-01"));
        assertTrue(t.startsWith("C: ya pasó (hace 2 días)"), t);
        assertTrue(t.contains("A: faltan 1 día\n") && t.contains("D: es hoy") && t.contains("B: faltan 9 días"), t);
        assertTrue(t.indexOf("D:") < t.indexOf("A:") && t.indexOf("A:") < t.indexOf("B:"));
    }

    @Test
    void faltasPermitidas() {
        String t = ReglasPorRol.Estudiante.faltasPermitidas(80, 6); // máximo 20 al 75 %
        assertTrue(t.contains(": 20") && t.contains("Todavía puedes faltar 14 veces"), t);
        assertTrue(ReglasPorRol.Estudiante.faltasPermitidas(80, 25).contains("superaste"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Estudiante.faltasPermitidas(10, 11));
    }

    @Test
    void metaDePromedio() {
        // (85*8 - 82*5) / 3 = 90
        assertTrue(ReglasPorRol.Estudiante.metaDePromedio(82, 5, 3, 85).contains("promedio de 90.0"));
        assertTrue(ReglasPorRol.Estudiante.metaDePromedio(50, 5, 1, 95).contains("no alcanzas"));
        assertTrue(ReglasPorRol.Estudiante.metaDePromedio(100, 5, 1, 60).contains("Ya aseguraste"));
    }

    @Test
    void sesionesDeEstudio() {
        String t = ReglasPorRol.Estudiante.sesionesDeEstudio(60, LocalTime.of(16, 0), 25, 5, 15); // 25+5+25+5+10
        assertTrue(t.contains("Sesión 3: 16:60".replace("16:60", "16:60")) || t.contains("Sesión 3"), t);
        assertTrue(t.contains("Sesiones: 3") && t.contains("Pausas: 10 min") && t.contains("Termina a las 17:10"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Estudiante.sesionesDeEstudio(60, LocalTime.of(16, 0), 25, 20, 10));
    }

    // ---- Padre ----
    @Test
    void presupuestoFamiliar() {
        String t = ReglasPorRol.Padre.presupuestoFamiliar(List.of("Mensualidad;4500;10", "Uniformes;3000;1"));
        assertTrue(t.contains("Total anual: RD$ 48,000.00") && t.contains("Promedio mensual: RD$ 4,000.00") && t.contains("«Mensualidad»"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Padre.presupuestoFamiliar(List.of("X;100;13")));
    }

    @Test
    void calendarioDeCuotasAbsorbeElRedondeo() {
        String t = ReglasPorRol.Padre.calendarioDeCuotas(new BigDecimal("100.00"), 3, LocalDate.of(2026, 12, 15));
        assertTrue(t.contains("Cuota 1: 2026-12-15 · RD$ 33.33") && t.contains("Cuota 3: 2027-02-15 · RD$ 33.34"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Padre.calendarioDeCuotas(BigDecimal.ZERO, 3, LocalDate.now()));
    }

    @Test
    void ahorroParaUtiles() {
        assertTrue(ReglasPorRol.Padre.ahorroParaUtiles(new BigDecimal("6800"), new BigDecimal("1500"), 4).contains("RD$ 1,325.00"));
        assertTrue(ReglasPorRol.Padre.ahorroParaUtiles(new BigDecimal("100"), new BigDecimal("100"), 4).contains("Ya reuniste"));
    }

    @Test
    void horaDeAcostarse() {
        String t = ReglasPorRol.Padre.horaDeAcostarse(10, LocalTime.of(6, 0));
        assertTrue(t.contains("entre 9 y 11 horas") && t.contains("entre las 19:00 y las 21:00"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Padre.horaDeAcostarse(2, LocalTime.of(6, 0)));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Padre.horaDeAcostarse(18, LocalTime.of(6, 0)));
    }

    @Test
    void tiempoDeTareas() {
        assertTrue(ReglasPorRol.Padre.tiempoDeTareas(4).contains("40 minutos"));
        assertTrue(ReglasPorRol.Padre.tiempoDeTareas(12).contains("120 minutos"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Padre.tiempoDeTareas(0));
    }

    // ---- Director ----
    @Test
    void ocupacionDeAulas() {
        String t = ReglasPorRol.Director.ocupacionDeAulas(List.of("A1;30;28", "A2;30;33"));
        assertTrue(t.contains("A2: 33/30 = 110.0 %") && t.contains("Sobrepobladas: A2 (+3)") && t.contains("61/60"), t);
        assertTrue(ReglasPorRol.Director.ocupacionDeAulas(List.of("A1;30;28")).contains("Ninguna aula"));
    }

    @Test
    void relacionEstudiantesDocente() {
        assertTrue(ReglasPorRol.Director.relacionEstudiantesDocente(500, 25, 25).contains("dentro de la meta"));
        assertTrue(ReglasPorRol.Director.relacionEstudiantesDocente(540, 20, 25).contains("22 docentes (2 más)"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Director.relacionEstudiantesDocente(10, 0, 25));
    }

    @Test
    void puntoDeEquilibrio() {
        String t = ReglasPorRol.Director.puntoDeEquilibrio(new BigDecimal("360000"), new BigDecimal("4500"), new BigDecimal("900")); // margen 3600 -> 100
        assertTrue(t.contains("Punto de equilibrio: 100 estudiantes"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Director.puntoDeEquilibrio(new BigDecimal("1"), new BigDecimal("500"), new BigDecimal("500")));
    }

    @Test
    void diasLectivos() {
        assertTrue(ReglasPorRol.Director.diasLectivos(205, 12, 6, 180).contains("187 de 180") && ReglasPorRol.Director.diasLectivos(205, 12, 6, 180).contains("7 días de margen"));
        assertTrue(ReglasPorRol.Director.diasLectivos(190, 12, 6, 180).contains("Faltan 8 días"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Director.diasLectivos(10, 8, 8, 180));
    }

    @Test
    void coberturaDeHoras() {
        String t = ReglasPorRol.Director.coberturaDeHoras(List.of("Mate;20;20", "Inglés;12;8", "Ciencias;16;18"));
        assertTrue(t.contains("Mate: cubierta") && t.contains("Inglés: faltan 4.0 h") && t.contains("Ciencias: sobran 2.0 h") && t.contains("46.0 h asignadas de 48.0"), t);
    }

    // ---- Secretaría ----
    @Test
    void esperaEnFila() {
        String t = ReglasPorRol.Secretaria.esperaEnFila(12, 6, 2); // 6 rondas × 6 = 36
        assertTrue(t.contains("unos 36.0 min") && t.contains("promedio aproximada: 18.0"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Secretaria.esperaEnFila(5, 6, 0));
    }

    @Test
    void expedienteCompletoIgnoraTildesYMayusculas() {
        String t = ReglasPorRol.Secretaria.expedienteCompleto(List.of("Acta de nacimiento", "Certificado médico"), List.of("ACTA DE NACIMIENTO", "certificado medico"));
        assertTrue(t.contains("2 de 2") && t.contains("completo"), t);
        assertTrue(ReglasPorRol.Secretaria.expedienteCompleto(List.of("Foto", "Cédula"), List.of("foto")).contains("Faltan: Cédula"));
    }

    @Test
    void agendaDeCitas() {
        String t = ReglasPorRol.Secretaria.agendaDeCitas(LocalTime.of(8, 0), LocalTime.of(9, 0), 20, 5);
        assertTrue(t.contains("1. 08:00 - 08:20") && t.contains("2. 08:25 - 08:45") && t.contains("Citas posibles: 2"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Secretaria.agendaDeCitas(LocalTime.of(9, 0), LocalTime.of(8, 0), 20, 5));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Secretaria.agendaDeCitas(LocalTime.of(8, 0), LocalTime.of(8, 10), 20, 5));
    }

    @Test
    void cuadreDeCaja() {
        BigDecimal fondo = new BigDecimal("2000");
        assertTrue(ReglasPorRol.Secretaria.cuadreDeCaja(fondo, List.of("4500", "3000"), new BigDecimal("9500")).contains("La caja cuadra"));
        assertTrue(ReglasPorRol.Secretaria.cuadreDeCaja(fondo, List.of("4500"), new BigDecimal("6000")).contains("Faltante de RD$ 500.00"));
        assertTrue(ReglasPorRol.Secretaria.cuadreDeCaja(fondo, List.of("4500"), new BigDecimal("7000")).contains("Sobrante de RD$ 500.00"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Secretaria.cuadreDeCaja(fondo, List.of("abc"), BigDecimal.ZERO));
    }

    @Test
    void vencimientos() {
        LocalDate hoy = LocalDate.of(2026, 12, 1);
        String t = ReglasPorRol.Secretaria.vencimientos(hoy, 30, List.of("A;2026-11-26", "B;2026-12-11", "C;2027-03-01"));
        assertTrue(t.contains("A (venció hace 5 días)") && t.contains("B (vence en 10 días)") && t.contains("Vigentes: C"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.Secretaria.vencimientos(hoy, 30, List.of("A;mañana")));
    }

    @Test
    void erroresDeFormularioSeMuestranSinFallar() {
        HerramientaEscolar h = CatalogoHerramientas.buscar("nota-ponderada").orElseThrow();
        Map<String, String> v = h.valoresIniciales();
        v.put("actividades", "Examen;80;50");
        var r = h.ejecutar(v);
        assertFalse(r.exito());
        assertTrue(r.texto().startsWith("No se pudo calcular"));
        assertEquals(25, IDS_PROFESOR.size() + IDS_ESTUDIANTE.size() + IDS_PADRE.size() + IDS_DIRECTOR.size() + IDS_SECRETARIA.size());
    }

    // ---- Generales ----
    @Test
    void montoEnLetras() {
        assertEquals("mil doscientos treinta y cuatro", ReglasPorRol.General.enLetras(1234));
        assertEquals("veintiún mil", ReglasPorRol.General.enLetras(21000));
        assertEquals("treinta y un mil uno", ReglasPorRol.General.enLetras(31001));
        assertEquals("cien", ReglasPorRol.General.enLetras(100));
        assertEquals("ciento uno", ReglasPorRol.General.enLetras(101));
        assertEquals("un millón", ReglasPorRol.General.enLetras(1_000_000));
        assertEquals("dos millones quinientos mil", ReglasPorRol.General.enLetras(2_500_000));
        assertEquals("cero", ReglasPorRol.General.enLetras(0));
        assertEquals("novecientos noventa y nueve millones novecientos noventa y nueve mil novecientos noventa y nueve", ReglasPorRol.General.enLetras(999_999_999));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.enLetras(1_000_000_000L));
        String t = ReglasPorRol.General.montoEnLetras(new BigDecimal("2500.5"));
        assertEquals("Dos mil quinientos pesos con 50/100 (RD$ 2,500.50)", t);
        assertEquals("Un peso con 00/100 (RD$ 1.00)", ReglasPorRol.General.montoEnLetras(BigDecimal.ONE));
        assertTrue(ReglasPorRol.General.montoEnLetras(new BigDecimal("21")).startsWith("Veintiún pesos"));
        assertTrue(ReglasPorRol.General.montoEnLetras(new BigDecimal("1031")).startsWith("Mil treinta y un pesos"));
        assertTrue(ReglasPorRol.General.montoEnLetras(new BigDecimal("2000000")).contains("millones de pesos"));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.montoEnLetras(new BigDecimal("-1")));
    }

    @Test
    void simulacroDeEvacuacion() {
        String t = ReglasPorRol.General.simulacroDeEvacuacion(320, 3, 40, 4); // 320/120 = 2.67
        assertTrue(t.contains("2.67 min") && t.contains("Cumple"), t);
        String t2 = ReglasPorRol.General.simulacroDeEvacuacion(320, 1, 40, 4); // 8 min -> 2 salidas
        assertTrue(t2.contains("8.0 min") && t2.contains("harían falta 2 salidas (1 más)"), t2);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.simulacroDeEvacuacion(10, 0, 40, 4));
    }

    @Test
    void controlDeBotiquin() {
        String t = ReglasPorRol.General.controlDeBotiquin(List.of("Gasas;12;20", "Alcohol;0;2", "Curitas;40;30"));
        assertTrue(t.contains("Agotados: Alcohol") && t.contains("Gasas (faltan 8.0)") && t.contains("En orden: 1 de 3"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.controlDeBotiquin(List.of("Gasas;-1;2")));
    }

    @Test
    void supervisionDeExcursion() {
        assertTrue(ReglasPorRol.General.supervisionDeExcursion(42, "Primaria alta (4.º a 6.º)").contains("al menos 3 adultos"));
        assertTrue(ReglasPorRol.General.supervisionDeExcursion(8, "Inicial").contains("al menos 1 adulto "));
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.supervisionDeExcursion(8, "Otro"));
    }

    @Test
    void diasHabiles() {
        // 2026-12-01 es martes; del 1 al 14: 2 fines de semana (6,7,13,14) -> 10 días laborables, menos un feriado (día 8).
        String t = ReglasPorRol.General.diasHabiles(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14), List.of("2026-12-08", "2026-12-12"));
        assertTrue(t.contains("Días del rango: 14") && t.contains("Fines de semana: 4") && t.contains("Feriados en días laborables: 1") && t.contains("Días hábiles: 9"), t);
        assertThrows(IllegalArgumentException.class, () -> ReglasPorRol.General.diasHabiles(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 1), List.of()));
    }

    @Test
    void lasHerramientasGeneralesTienenSusRoles() {
        for (String id : List.of("simulacro-evacuacion", "control-botiquin", "supervision-excursion", "monto-en-letras", "dias-habiles")) {
            HerramientaEscolar h = CatalogoHerramientas.buscar(id).orElseThrow();
            assertTrue(h.visiblePara(Rol.ADMIN) && h.visiblePara(Rol.DIRECTOR) && h.visiblePara(Rol.SECRETARIA), id);
            assertTrue(h.ejecutar(h.valoresIniciales()).exito(), id + " -> " + h.ejecutar(h.valoresIniciales()).texto());
        }
        assertFalse(CatalogoHerramientas.buscar("control-botiquin").orElseThrow().visiblePara(Rol.ESTUDIANTE));
        assertTrue(CatalogoHerramientas.buscar("dias-habiles").orElseThrow().visiblePara(Rol.ESTUDIANTE));
    }
}
