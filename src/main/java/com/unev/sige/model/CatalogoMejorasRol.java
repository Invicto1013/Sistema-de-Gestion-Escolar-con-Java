package com.unev.sige.model;

import static com.unev.sige.model.HerramientaEscolar.Campo.ent;
import static com.unev.sige.model.HerramientaEscolar.Campo.fecha;
import static com.unev.sige.model.HerramientaEscolar.Campo.hora;
import static com.unev.sige.model.HerramientaEscolar.Campo.lista;
import static com.unev.sige.model.HerramientaEscolar.Campo.num;
import static com.unev.sige.model.HerramientaEscolar.Campo.op;
import static com.unev.sige.model.HerramientaEscolar.roles;

import java.time.LocalDate;
import java.util.List;

/**
 * Cinco herramientas nuevas por rol (profesor, estudiante, padre o tutor, director y secretaría).
 * Se suman al catálogo general; el administrador las ve todas, el director también ve las del profesor
 * y el padre o tutor también ve las del estudiante.
 */
final class CatalogoMejorasRol {

    private static final String ACADEMICO = "Académico";
    private static final String DOCENTES = "Docentes";
    private static final String ADMINISTRACION = "Administración";
    private static final String FAMILIA = "Familia y comunidad";
    private static final String BIENESTAR = "Bienestar y seguridad";
    private static final String DIGITAL = "Documentos y códigos";

    private CatalogoMejorasRol() { }

    private static String hoy(int dias) { return LocalDate.now().plusDays(dias).toString(); }

    private static HerramientaEscolar h(String id, String grupo, String titulo, String desc, Rol rol,
            List<HerramientaEscolar.Campo> campos, java.util.function.Function<HerramientaEscolar.Entrada, String> f) {
        // El director también ve las del profesor y el padre o tutor también ve las del estudiante.
        var visibles = rol == Rol.PROFESOR ? roles(Rol.PROFESOR, Rol.DIRECTOR)
                : rol == Rol.ESTUDIANTE ? roles(Rol.ESTUDIANTE, Rol.PADRE) : roles(rol);
        return new HerramientaEscolar(id, grupo, titulo, desc, visibles, campos, f);
    }

    static List<HerramientaEscolar> todas() {
        List<HerramientaEscolar> l = new java.util.ArrayList<>();

        // ---------- Profesor ----------
        l.add(h("ritmo-correccion", DOCENTES, "Ritmo de corrección", "Cuántas horas de corrección tiene por delante y si caben en su tiempo.", Rol.PROFESOR,
                List.of(ent("trabajos", "Trabajos por corregir", "60"), num("minutos", "Minutos por trabajo", "6"),
                        ent("dias", "Días hasta la entrega de notas", "5"), num("horas", "Horas diarias que puede dedicar", "1.5")),
                e -> ReglasPorRol.Profesor.ritmoCorreccion(e.ent("trabajos"), e.dbl("minutos"), e.ent("dias"), e.dbl("horas"))));

        l.add(h("distribucion-notas", ACADEMICO, "Distribución de notas del grupo", "Promedio, mediana, aprobados y cantidad por letra.", Rol.PROFESOR,
                List.of(lista("notas", "Notas (0-100, separadas por coma)", "95, 84, 71, 58, 66, 79, 88")),
                e -> ReglasPorRol.Profesor.distribucion(e.items("notas"))));

        l.add(h("ajuste-notas", ACADEMICO, "Ajuste de notas", "Qué pasa con el promedio y los aprobados al sumar puntos a todo el grupo.", Rol.PROFESOR,
                List.of(lista("notas", "Notas (0-100, separadas por coma)", "95, 84, 71, 58, 66, 69"), num("puntos", "Puntos a sumar (0-30)", "5")),
                e -> ReglasPorRol.Profesor.ajusteDeNotas(e.items("notas"), e.dbl("puntos"))));

        l.add(h("reparto-clase", DOCENTES, "Reparto del tiempo de clase", "Minutos para inicio, desarrollo, práctica y cierre de la clase.", Rol.PROFESOR,
                List.of(ent("minutos", "Duración de la clase (min)", "90"), num("inicio", "Inicio (%)", "10"), num("desarrollo", "Desarrollo (%)", "40"),
                        num("practica", "Práctica (%)", "40"), num("cierre", "Cierre (%)", "10")),
                e -> ReglasPorRol.Profesor.repartoDeClase(e.ent("minutos"), e.dbl("inicio"), e.dbl("desarrollo"), e.dbl("practica"), e.dbl("cierre"))));

        l.add(h("nota-ponderada", ACADEMICO, "Nota final ponderada", "Calcula la nota con actividades de distinto peso (los pesos suman 100).", Rol.PROFESOR,
                List.of(lista("actividades", "Una por línea: actividad;nota;peso %", "Examen;85;40\nTareas;92;30\nProyecto;78;30")),
                e -> ReglasPorRol.Profesor.notaPonderada(e.lineas("actividades"))));

        // ---------- Estudiante ----------
        l.add(h("plan-estudio", ACADEMICO, "Plan de estudio semanal", "Reparte tus horas de estudio según la dificultad de cada asignatura.", Rol.ESTUDIANTE,
                List.of(lista("asignaturas", "Una por línea: asignatura;dificultad (1 a 5)", "Matemática;5\nLengua Española;3\nCiencias;4\nInglés;2"),
                        num("horas", "Horas de estudio por semana", "10")),
                e -> ReglasPorRol.Estudiante.planDeEstudio(e.lineas("asignaturas"), e.dbl("horas"))));

        l.add(h("cuenta-regresiva", ACADEMICO, "Cuenta regresiva de exámenes", "Cuántos días faltan para cada examen o entrega.", Rol.ESTUDIANTE,
                List.of(fecha("hoy", "Fecha de hoy", hoy(0)), lista("examenes", "Una por línea: nombre;fecha (AAAA-MM-DD)",
                        "Matemática;" + hoy(9) + "\nCiencias;" + hoy(4) + "\nProyecto final;" + hoy(20))),
                e -> ReglasPorRol.Estudiante.cuentaRegresiva(e.fecha("hoy"), e.lineas("examenes"))));

        l.add(h("faltas-permitidas", ACADEMICO, "Faltas que aún puedo tener", "Cuántas ausencias te quedan para no bajar de la asistencia mínima.", Rol.ESTUDIANTE,
                List.of(ent("clases", "Clases totales del período", "80"), ent("faltas", "Faltas hasta hoy", "6")),
                e -> ReglasPorRol.Estudiante.faltasPermitidas(e.ent("clases"), e.ent("faltas"))));

        l.add(h("meta-promedio", ACADEMICO, "Meta de promedio", "Promedio que necesitas en lo que falta para llegar a tu meta general.", Rol.ESTUDIANTE,
                List.of(num("actual", "Promedio actual (0-100)", "82"), ent("cursadas", "Asignaturas ya evaluadas", "5"),
                        ent("restantes", "Asignaturas que faltan", "3"), num("meta", "Promedio que quieres alcanzar", "85")),
                e -> ReglasPorRol.Estudiante.metaDePromedio(e.dbl("actual"), e.ent("cursadas"), e.ent("restantes"), e.dbl("meta"))));

        l.add(h("sesiones-estudio", ACADEMICO, "Sesiones de estudio con pausas", "Divide tu tiempo en bloques de estudio y descansos (técnica Pomodoro).", Rol.ESTUDIANTE,
                List.of(ent("total", "Tiempo total de estudio (min)", "120"), hora("inicio", "Hora de inicio", "16:00"), ent("foco", "Bloque de estudio (min)", "25"),
                        ent("corta", "Pausa corta (min)", "5"), ent("larga", "Pausa larga cada 4 bloques (min)", "15")),
                e -> ReglasPorRol.Estudiante.sesionesDeEstudio(e.ent("total"), e.hora("inicio"), e.ent("foco"), e.ent("corta"), e.ent("larga"))));

        // ---------- Padre / tutor ----------
        l.add(h("presupuesto-familiar", FAMILIA, "Presupuesto escolar familiar", "Cuánto cuesta el año escolar y cuánto apartar cada mes.", Rol.PADRE,
                List.of(lista("gastos", "Una por línea: concepto;monto;pagos al año", "Mensualidad;4500;10\nInscripción;3000;1\nUniformes;5200;1\nÚtiles;6800;1\nTransporte;1800;10")),
                e -> ReglasPorRol.Padre.presupuestoFamiliar(e.lineas("gastos"))));

        l.add(h("calendario-cuotas", FAMILIA, "Calendario de cuotas", "Divide un pago en cuotas mensuales con sus fechas.", Rol.PADRE,
                List.of(num("total", "Monto total (RD$)", "12000"), ent("cuotas", "Número de cuotas", "4"), fecha("primera", "Fecha de la primera cuota", hoy(15))),
                e -> ReglasPorRol.Padre.calendarioDeCuotas(e.dec("total"), e.ent("cuotas"), e.fecha("primera"))));

        l.add(h("ahorro-utiles", FAMILIA, "Ahorro para los útiles", "Cuánto aportar cada mes para tener los útiles a tiempo.", Rol.PADRE,
                List.of(num("costo", "Costo estimado (RD$)", "6800"), num("ahorrado", "Ya ahorrado (RD$)", "1500"), ent("meses", "Meses que faltan", "4")),
                e -> ReglasPorRol.Padre.ahorroParaUtiles(e.dec("costo"), e.dec("ahorrado"), e.ent("meses"))));

        l.add(h("sueno-escolar", FAMILIA, "Hora de acostarse", "Cuántas horas necesita dormir según la edad y a qué hora acostarse.", Rol.PADRE,
                List.of(ent("edad", "Edad del estudiante (3 a 17)", "10"), hora("levantarse", "Hora de levantarse", "06:00")),
                e -> ReglasPorRol.Padre.horaDeAcostarse(e.ent("edad"), e.hora("levantarse"))));

        l.add(h("tiempo-tareas", FAMILIA, "Tiempo de tareas por grado", "Minutos diarios de tarea que se sugieren según el grado.", Rol.PADRE,
                List.of(ent("grado", "Grado (1 a 12)", "4")),
                e -> ReglasPorRol.Padre.tiempoDeTareas(e.ent("grado"))));

        // ---------- Director ----------
        l.add(h("ocupacion-aulas", ADMINISTRACION, "Ocupación de aulas", "Porcentaje de uso de cada aula y cuáles están sobrepobladas.", Rol.DIRECTOR,
                List.of(lista("aulas", "Una por línea: aula;capacidad;matriculados", "Aula 1;30;28\nAula 2;30;33\nAula 3;25;18")),
                e -> ReglasPorRol.Director.ocupacionDeAulas(e.lineas("aulas"))));

        l.add(h("relacion-estudiantes-docente", ADMINISTRACION, "Estudiantes por docente", "Compara la relación estudiantes-docente con la meta del centro.", Rol.DIRECTOR,
                List.of(ent("estudiantes", "Estudiantes matriculados", "540"), ent("docentes", "Docentes", "22"), ent("meta", "Meta de estudiantes por docente", "25")),
                e -> ReglasPorRol.Director.relacionEstudiantesDocente(e.ent("estudiantes"), e.ent("docentes"), e.ent("meta"))));

        l.add(h("punto-equilibrio", ADMINISTRACION, "Punto de equilibrio", "Estudiantes necesarios para cubrir los costos fijos del centro.", Rol.DIRECTOR,
                List.of(num("fijos", "Costos fijos mensuales (RD$)", "850000"), num("cuota", "Cuota mensual por estudiante (RD$)", "4500"),
                        num("variable", "Costo variable por estudiante (RD$)", "900")),
                e -> ReglasPorRol.Director.puntoDeEquilibrio(e.dec("fijos"), e.dec("cuota"), e.dec("variable"))));

        l.add(h("dias-lectivos", ADMINISTRACION, "Cumplimiento de días lectivos", "Días efectivos de clase frente al mínimo del año escolar.", Rol.DIRECTOR,
                List.of(ent("calendario", "Días del calendario escolar", "205"), ent("feriados", "Feriados y días no laborables", "12"),
                        ent("perdidos", "Días perdidos (clima, paros, etc.)", "6"), ent("minimo", "Mínimo requerido de días lectivos", "180")),
                e -> ReglasPorRol.Director.diasLectivos(e.ent("calendario"), e.ent("feriados"), e.ent("perdidos"), e.ent("minimo"))));

        l.add(h("cobertura-horas", ADMINISTRACION, "Cobertura de horas por asignatura", "Horas requeridas contra horas con docente asignado.", Rol.DIRECTOR,
                List.of(lista("asignaturas", "Una por línea: asignatura;horas requeridas;horas asignadas", "Matemática;20;20\nInglés;12;8\nCiencias;16;18\nEducación Física;8;6")),
                e -> ReglasPorRol.Director.coberturaDeHoras(e.lineas("asignaturas"))));

        // ---------- Secretaría ----------
        l.add(h("espera-fila", ADMINISTRACION, "Espera en la fila de atención", "Tiempo estimado de espera según las personas y las ventanillas.", Rol.SECRETARIA,
                List.of(ent("personas", "Personas en fila", "12"), num("minutos", "Minutos por trámite", "6"), ent("ventanillas", "Ventanillas abiertas", "2")),
                e -> ReglasPorRol.Secretaria.esperaEnFila(e.ent("personas"), e.dbl("minutos"), e.ent("ventanillas"))));

        l.add(h("expediente-completo", ADMINISTRACION, "Expediente completo", "Qué documentos faltan por entregar en un expediente.", Rol.SECRETARIA,
                List.of(lista("requisitos", "Requisitos (separados por coma)", "Acta de nacimiento, Certificado médico, Boletín anterior, Foto 2x2, Cédula del tutor"),
                        lista("entregados", "Entregados (separados por coma)", "Acta de nacimiento, Foto 2x2")),
                e -> ReglasPorRol.Secretaria.expedienteCompleto(e.items("requisitos"), e.items("entregados"))));

        l.add(h("agenda-citas", ADMINISTRACION, "Agenda de citas", "Horarios de citas dentro de una franja de atención.", Rol.SECRETARIA,
                List.of(hora("inicio", "Hora de inicio", "08:00"), hora("fin", "Hora final", "12:00"), ent("duracion", "Duración de cada cita (min)", "20"), ent("pausa", "Pausa entre citas (min)", "5")),
                e -> ReglasPorRol.Secretaria.agendaDeCitas(e.hora("inicio"), e.hora("fin"), e.ent("duracion"), e.ent("pausa"))));

        l.add(h("cuadre-caja", ADMINISTRACION, "Cuadre de caja", "Compara el efectivo esperado con el contado al cierre.", Rol.SECRETARIA,
                List.of(num("fondo", "Fondo inicial (RD$)", "2000"), lista("cobros", "Cobros en efectivo (uno por línea)", "4500\n3000\n1250.50\n800"),
                        num("contado", "Efectivo contado (RD$)", "11550.50")),
                e -> ReglasPorRol.Secretaria.cuadreDeCaja(e.dec("fondo"), e.lineas("cobros"), e.dec("contado"))));

        l.add(h("vencimientos", ADMINISTRACION, "Vencimiento de documentos", "Documentos vencidos y por vencer, para avisar a tiempo.", Rol.SECRETARIA,
                List.of(fecha("hoy", "Fecha de hoy", hoy(0)), ent("aviso", "Avisar con (días)", "30"),
                        lista("documentos", "Una por línea: documento;vencimiento (AAAA-MM-DD)",
                                "Certificado médico;" + hoy(12) + "\nSeguro escolar;" + hoy(-5) + "\nAutorización de excursión;" + hoy(90))),
                e -> ReglasPorRol.Secretaria.vencimientos(e.fecha("hoy"), e.ent("aviso"), e.lineas("documentos"))));

        // ---------- Generales (varios roles) ----------
        l.add(new HerramientaEscolar("simulacro-evacuacion", BIENESTAR, "Tiempo de evacuación", "Estima cuánto tarda en evacuarse el centro y si las salidas alcanzan.",
                roles(Rol.DIRECTOR, Rol.PROFESOR, Rol.SECRETARIA),
                List.of(ent("personas", "Personas en el edificio", "320"), ent("salidas", "Salidas disponibles", "3"),
                        num("flujo", "Personas por minuto por salida", "40"), num("meta", "Meta de evacuación (min)", "4")),
                e -> ReglasPorRol.General.simulacroDeEvacuacion(e.ent("personas"), e.ent("salidas"), e.dbl("flujo"), e.dbl("meta"))));

        l.add(new HerramientaEscolar("control-botiquin", BIENESTAR, "Control del botiquín", "Qué artículos del botiquín hay que reponer.",
                roles(Rol.SECRETARIA, Rol.DIRECTOR),
                List.of(lista("articulos", "Una por línea: artículo;existencia;mínimo", "Gasas;12;20\nAlcohol;0;2\nTermómetro;2;1\nCuritas;40;30")),
                e -> ReglasPorRol.General.controlDeBotiquin(e.lineas("articulos"))));

        l.add(new HerramientaEscolar("supervision-excursion", BIENESTAR, "Adultos para una excursión", "Cuántos adultos acompañantes se necesitan según el nivel del grupo.",
                roles(Rol.PROFESOR, Rol.DIRECTOR, Rol.SECRETARIA),
                List.of(ent("estudiantes", "Estudiantes que van", "42"),
                        op("nivel", "Nivel del grupo", "Primaria alta (4.º a 6.º)", "Inicial", "Primaria baja (1.º a 3.º)", "Secundaria")),
                e -> ReglasPorRol.General.supervisionDeExcursion(e.ent("estudiantes"), e.txt("nivel"))));

        l.add(new HerramientaEscolar("monto-en-letras", DIGITAL, "Monto en letras", "Escribe un monto en pesos con letras, para recibos y cheques.",
                roles(Rol.SECRETARIA, Rol.DIRECTOR, Rol.PADRE),
                List.of(num("monto", "Monto (RD$)", "12345.50")),
                e -> ReglasPorRol.General.montoEnLetras(e.dec("monto"))));

        l.add(new HerramientaEscolar("dias-habiles", ADMINISTRACION, "Días hábiles entre dos fechas", "Cuenta los días de lunes a viernes sin contar feriados.",
                roles(Rol.ESTUDIANTE, Rol.PADRE, Rol.PROFESOR, Rol.DIRECTOR, Rol.SECRETARIA),
                List.of(fecha("desde", "Desde", hoy(0)), fecha("hasta", "Hasta", hoy(30)),
                        lista("feriados", "Feriados (AAAA-MM-DD, separados por coma)", hoy(10))),
                e -> ReglasPorRol.General.diasHabiles(e.fecha("desde"), e.fecha("hasta"), e.items("feriados"))));

        l.add(new HerramientaEscolar("reparto-grupos", ADMINISTRACION, "Reparto en grupos", "Divide los estudiantes en grupos parejos según el máximo por aula.",
                roles(Rol.PROFESOR, Rol.DIRECTOR, Rol.SECRETARIA),
                List.of(ent("estudiantes", "Estudiantes a repartir", "47"), ent("maximo", "Máximo por grupo", "12")),
                e -> ReglasPorRol.General.repartoEnGrupos(e.ent("estudiantes"), e.ent("maximo"))));

        l.add(new HerramientaEscolar("peso-mochila", FAMILIA, "Peso de la mochila", "Compara el peso de la mochila con el del estudiante (referencia del 10 %).",
                roles(Rol.ESTUDIANTE, Rol.PADRE),
                List.of(num("estudiante", "Peso del estudiante (kg)", "40"), num("mochila", "Peso de la mochila (kg)", "5")),
                e -> ReglasPorRol.General.pesoDeMochila(e.dbl("estudiante"), e.dbl("mochila"))));

        l.add(new HerramientaEscolar("tiempo-traslado", FAMILIA, "Hora de salir de casa", "A qué hora salir y despertarse para llegar a tiempo a clase.",
                roles(Rol.ESTUDIANTE, Rol.PADRE),
                List.of(hora("llegada", "Hora de llegada al centro", "07:45"), ent("viaje", "Minutos de viaje", "35"),
                        ent("preparacion", "Minutos para prepararse", "60"), ent("colchon", "Minutos de colchón", "10")),
                e -> ReglasPorRol.General.tiempoDeTraslado(e.hora("llegada"), e.ent("viaje"), e.ent("preparacion"), e.ent("colchon"))));

        l.add(new HerramientaEscolar("consumo-papel", ADMINISTRACION, "Consumo de papel", "Resmas y costo mensual y anual de papel del centro.",
                roles(Rol.SECRETARIA, Rol.DIRECTOR),
                List.of(ent("estudiantes", "Estudiantes", "800"), ent("hojas", "Hojas por estudiante al mes (1-30)", "20"),
                        ent("resma", "Hojas por resma", "500"), num("precio", "Precio de una resma (RD$)", "380")),
                e -> ReglasPorRol.General.consumoDePapel(e.ent("estudiantes"), e.ent("hojas"), e.ent("resma"), e.dec("precio"))));

        return List.copyOf(l);
    }
}
