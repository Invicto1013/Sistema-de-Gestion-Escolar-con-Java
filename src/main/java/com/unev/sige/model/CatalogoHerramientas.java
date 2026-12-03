package com.unev.sige.model;

import static com.unev.sige.model.HerramientaEscolar.Campo.ent;
import static com.unev.sige.model.HerramientaEscolar.Campo.fecha;
import static com.unev.sige.model.HerramientaEscolar.Campo.hora;
import static com.unev.sige.model.HerramientaEscolar.Campo.lista;
import static com.unev.sige.model.HerramientaEscolar.Campo.num;
import static com.unev.sige.model.HerramientaEscolar.Campo.op;
import static com.unev.sige.model.HerramientaEscolar.Campo.sn;
import static com.unev.sige.model.HerramientaEscolar.Campo.texto;
import static com.unev.sige.model.HerramientaEscolar.roles;
import static com.unev.sige.model.Rol.DIRECTOR;
import static com.unev.sige.model.Rol.ESTUDIANTE;
import static com.unev.sige.model.Rol.PADRE;
import static com.unev.sige.model.Rol.PROFESOR;
import static com.unev.sige.model.Rol.SECRETARIA;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Catálogo de herramientas escolares visibles según el rol. Cada entrada conecta una regla del paquete
 * {@code model} (calculadora o validador) con un formulario. El administrador ve todas.
 */
public final class CatalogoHerramientas {

    /** Orden fijo en que se muestran los grupos. */
    public static final List<String> GRUPOS = List.of("Académico", "Docentes", "Bienestar y seguridad",
            "Administración", "Familia y comunidad", "Documentos y códigos");

    private static final String ACADEMICO = "Académico";
    private static final String DOCENTES = "Docentes";
    private static final String BIENESTAR = "Bienestar y seguridad";
    private static final String ADMINISTRACION = "Administración";
    private static final String FAMILIA = "Familia y comunidad";
    private static final String DIGITAL = "Documentos y códigos";

    private static final List<HerramientaEscolar> TODAS = construir();

    private CatalogoHerramientas() { }

    public static List<HerramientaEscolar> todas() { return TODAS; }

    public static List<HerramientaEscolar> paraRol(Rol rol) {
        return TODAS.stream().filter(h -> h.visiblePara(rol)).toList();
    }

    /** Campos que se usan para calcular pero NUNCA se guardan en la base de datos (datos personales o secretos). */
    private static final java.util.Map<String, Set<String>> NO_SE_GUARDAN =
            java.util.Map.of("retiro-estudiante", Set.of("cedula", "pin", "pinIngresado"),
                    "control-visitantes", Set.of("nombre", "documento"),
                    "protocolo-acoso", Set.of("descripcion"),
                    "cuadro-honor", Set.of("estudiantes"),
                    "alergia-medicamento", Set.of("telefono"));

    public static boolean noSeGuarda(String herramientaId, String campo) {
        return NO_SE_GUARDAN.getOrDefault(herramientaId, Set.of()).contains(campo);
    }

    /** Las herramientas del rol agrupadas en el orden de {@link #GRUPOS} y, dentro de cada grupo, por título (alfabético en español). */
    public static java.util.Map<String, List<HerramientaEscolar>> porGrupo(Rol rol) {
        java.text.Collator orden = java.text.Collator.getInstance(java.util.Locale.forLanguageTag("es"));
        java.util.Map<String, List<HerramientaEscolar>> r = new java.util.LinkedHashMap<>();
        for (String g : GRUPOS) {
            List<HerramientaEscolar> delGrupo = paraRol(rol).stream().filter(h -> h.grupo().equals(g))
                    .sorted((x, y) -> orden.compare(x.titulo(), y.titulo())).toList();
            if (!delGrupo.isEmpty()) r.put(g, delGrupo);
        }
        return r;
    }

    /** Identificador sin tildes ni espacios de un grupo (para anclas y para recordar qué grupo está abierto). */
    public static String slug(String grupo) {
        String s = java.text.Normalizer.normalize(grupo == null ? "" : grupo, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return s.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    public static Optional<HerramientaEscolar> buscar(String id) {
        return TODAS.stream().filter(h -> h.id().equals(id)).findFirst();
    }

    private static String si(boolean b) { return b ? "Sí" : "No"; }

    private static String hoy(int dias) { return LocalDate.now().plusDays(dias).toString(); }

    private static HerramientaEscolar herramienta(String id, String grupo, String titulo, String desc, Set<Rol> r,
            List<HerramientaEscolar.Campo> campos, java.util.function.Function<HerramientaEscolar.Entrada, String> f) {
        return new HerramientaEscolar(id, grupo, titulo, desc, r, campos, f);
    }

    private static HerramientaEscolar codigo(String id, String grupo, String titulo, String desc, String ejemplo,
            String formato, Predicate<String> valida, Set<Rol> r) {
        return herramienta(id, grupo, titulo, desc, r, List.of(texto("codigo", "Código", ejemplo)),
                e -> "Código «" + e.txt("codigo") + "»: " + (valida.test(e.txt("codigo")) ? "VÁLIDO" : "NO VÁLIDO")
                        + "\nFormato esperado: " + formato + " (ejemplo " + ejemplo + ")");
    }

    private static List<HerramientaEscolar> construir() {
        List<HerramientaEscolar> l = new ArrayList<>();

        // ---------- Académico ----------
        l.add(herramienta("aptitud-fisica", ACADEMICO, "Aptitud física", "Califica el desempeño deportivo con cuatro pruebas.",
                roles(PROFESOR, DIRECTOR),
                List.of(num("velocidad", "Velocidad 50 m (segundos)", "8.5"), ent("abdominales", "Abdominales en 1 minuto", "35"),
                        num("flexibilidad", "Flexibilidad (cm)", "25"), num("resistencia", "Resistencia Cooper (metros)", "2400")),
                e -> "Desempeño: " + CalculadorAptitudFisica.calificarDesempeno(new CalculadorAptitudFisica.EvaluacionFisica(
                        e.dbl("velocidad"), e.ent("abdominales"), e.dbl("flexibilidad"), e.dbl("resistencia")))));

        l.add(herramienta("promedio-grupal", ACADEMICO, "Estadísticas de un grupo", "Promedio, mediana, aprobación y distribución de notas.",
                roles(PROFESOR, DIRECTOR),
                List.of(lista("notas", "Notas (0-100, separadas por coma)", "85, 70, 92, 55, 78, 64, 88")),
                e -> {
                    List<BigDecimal> notas = e.items("notas").stream().map(s -> {
                        try { return new BigDecimal(s.replace(',', '.')); }
                        catch (NumberFormatException x) { throw new IllegalArgumentException("Nota no válida: " + s); }
                    }).toList();
                    CalculadorPromedioGrupal.EstadisticasGrupo g = CalculadorPromedioGrupal.calcular(notas);
                    return "Estudiantes: " + g.totalEstudiantes() + "\nPromedio: " + g.promedio() + "   Mediana: " + g.mediana()
                            + "\nMáxima: " + g.notaMaxima() + "   Mínima: " + g.notaMinima()
                            + "\nAprobados: " + g.aprobados() + "   Reprobados: " + g.reprobados()
                            + "\nTasa de aprobación: " + g.tasaAprobacion() + " %"
                            + "\nDistribución: " + CalculadorPromedioGrupal.distribucionPorRango(notas);
                }));

        l.add(herramienta("prueba-diagnostica", ACADEMICO, "Prueba diagnóstica", "Nivel de entrada en matemáticas y lectura.",
                roles(PROFESOR, DIRECTOR),
                List.of(num("mat", "Puntaje de matemáticas (0-100)", "75"), num("lec", "Puntaje de lectura (0-100)", "68")),
                e -> {
                    CalculadorPruebaDiagnostica.ResultadoDiagnostico r = CalculadorPruebaDiagnostica.evaluar(e.dbl("mat"), e.dbl("lec"));
                    return "Promedio diagnóstico: " + r.promedioDiagnostico() + "\nNivel: " + r.nivel()
                            + "\nRequiere refuerzo pedagógico: " + si(r.requiereRefuerzoPedagogico());
                }));

        l.add(herramienta("riesgo-desercion", ACADEMICO, "Riesgo de deserción", "Índice de riesgo según inasistencias, notas y conducta.",
                roles(PROFESOR, DIRECTOR),
                List.of(num("inasistencia", "Inasistencias (%)", "25"), num("promedio", "Promedio de calificaciones", "70"),
                        ent("faltas", "Faltas de conducta", "1")),
                e -> {
                    CalculadorRiesgoDesercion.DiagnosticoRiesgo d = CalculadorRiesgoDesercion.evaluar(
                            e.dbl("inasistencia"), e.dbl("promedio"), e.ent("faltas"));
                    return "Índice de riesgo: " + d.indiceRiesgoPonderado() + " / 100\nNivel: " + d.nivel().getDescripcion()
                            + "\nIntervención inmediata: " + si(d.requiereIntervencionInmediata()) + "\nMotivo: " + d.motivoPrincipal();
                }));

        l.add(herramienta("creditos", ACADEMICO, "Créditos académicos", "Créditos aprobados, promedio ponderado y elegibilidad de graduación.",
                roles(DIRECTOR, SECRETARIA, ESTUDIANTE),
                List.of(lista("asignaturas", "Una por línea: código;nombre;créditos;nota",
                        "MAT-101;Matemática;4;88\nLEN-101;Lengua Española;4;72\nCIE-101;Ciencias;3;65")),
                e -> {
                    List<CalculadorCreditosAcademicos.AsignaturaCursada> lista = new ArrayList<>();
                    for (String linea : e.lineas("asignaturas")) {
                        String[] p = linea.split(";");
                        if (p.length != 4) throw new IllegalArgumentException("Formato de línea no válido: " + linea);
                        try {
                            lista.add(new CalculadorCreditosAcademicos.AsignaturaCursada(p[0].trim(), p[1].trim(),
                                    Integer.parseInt(p[2].trim()), new BigDecimal(p[3].trim().replace(',', '.'))));
                        } catch (NumberFormatException x) {
                            throw new IllegalArgumentException("Créditos o nota no numéricos en: " + linea);
                        }
                    }
                    CalculadorCreditosAcademicos.ResumenCreditos r = CalculadorCreditosAcademicos.calcular(lista);
                    return "Créditos aprobados: " + r.creditosAprobados() + " de " + r.creditosRequeridos()
                            + "\nCréditos pendientes: " + r.creditosPendientes() + "\nPromedio acumulado: " + r.promedioAcumulado()
                            + "\nElegible para graduación: " + si(r.eligibleGraduacion());
                }));

        l.add(herramienta("proyecto-integrador", ACADEMICO, "Proyecto integrador", "Valida el proyecto y calcula la nota con la rúbrica ponderada.",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (PROY-…)", "PROY-001"), texto("titulo", "Título (mín. 10 caracteres)", "Huerto escolar sostenible"),
                        lista("integrantes", "Integrantes (códigos, 1 a 5)", "E-101, E-102, E-103"),
                        num("n1", "Planteamiento del problema (20 %)", "85"), num("n2", "Marco teórico (20 %)", "80"),
                        num("n3", "Metodología (20 %)", "78"), num("n4", "Resultados y análisis (25 %)", "82"),
                        num("n5", "Presentación oral (15 %)", "90")),
                e -> {
                    ValidadorProyectoIntegrador.RubricaEvaluacion rub = new ValidadorProyectoIntegrador.RubricaEvaluacion(
                            e.dec("n1"), e.dec("n2"), e.dec("n3"), e.dec("n4"), e.dec("n5"));
                    ValidadorProyectoIntegrador.ResultadoValidacion r = ValidadorProyectoIntegrador.validar(
                            new ValidadorProyectoIntegrador.ProyectoIntegrador(e.txt("codigo"), e.txt("titulo"), e.items("integrantes"), rub));
                    return (r.valido() ? "Proyecto válido" : "Proyecto no válido") + ": " + r.mensaje()
                            + (r.valido() ? "\nNota final: " + r.notaFinal() + "\nAprobado: " + si(ValidadorProyectoIntegrador.aprobado(rub)) : "");
                }));

        l.add(herramienta("plan-refuerzo", ACADEMICO, "Plan de refuerzo académico", "Valida el plan y mide la mejora de la nota.",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (REF-…)", "REF-001"), texto("estudiante", "Código del estudiante", "E-101"),
                        texto("asignatura", "Asignatura", "Matemática"), num("inicial", "Nota inicial", "55"),
                        ent("sesiones", "Sesiones planificadas (3 a 30)", "10"), fecha("inicio", "Fecha de inicio", hoy(1)),
                        fecha("fin", "Fecha de fin", hoy(45)), op("estatus", "Estatus", ValidadorPlanRefuerzoAcademico.EstatusRefuerzo.class),
                        num("final", "Nota final (para medir la mejora)", "72")),
                e -> {
                    BigDecimal inicial = e.dec("inicial");
                    ValidadorPlanRefuerzoAcademico.ResultadoValidacion r = ValidadorPlanRefuerzoAcademico.validar(
                            new ValidadorPlanRefuerzoAcademico.PlanRefuerzo(e.txt("codigo"), e.txt("estudiante"), e.txt("asignatura"),
                                    inicial, e.ent("sesiones"), e.fecha("inicio"), e.fecha("fin"),
                                    e.enumerado(ValidadorPlanRefuerzoAcademico.EstatusRefuerzo.class, "estatus")));
                    return (r.aprobado() ? "Plan válido" : "Plan no válido") + ": " + r.mensaje()
                            + "\nRequiere refuerzo: " + si(ValidadorPlanRefuerzoAcademico.requiereRefuerzo(inicial))
                            + "\nMejora de la nota: " + ValidadorPlanRefuerzoAcademico.calcularPorcentajeMejora(inicial, e.dec("final")) + " %";
                }));

        l.add(herramienta("feria-cientifica", ACADEMICO, "Feria científica", "Puntaje y lugar de un proyecto según el baremo.",
                roles(PROFESOR, DIRECTOR),
                List.of(num("original", "Originalidad (0-25)", "20"), num("rigor", "Rigor científico (0-30)", "25"),
                        num("exposicion", "Exposición oral (0-25)", "20"), num("prototipo", "Prototipo práctico (0-20)", "15")),
                e -> {
                    double p = CalculadorFeriaCientifica.calcularPuntajeTotal(new CalculadorFeriaCientifica.EvaluacionProyecto(
                            e.dbl("original"), e.dbl("rigor"), e.dbl("exposicion"), e.dbl("prototipo")));
                    return "Puntaje total: " + p + " / 100\nResultado: " + CalculadorFeriaCientifica.determinarLugar(p);
                }));

        l.add(herramienta("calendario", ACADEMICO, "Días hábiles del calendario", "Cuenta los días hábiles de un rango descontando feriados.",
                roles(DIRECTOR, SECRETARIA, PROFESOR, ESTUDIANTE, PADRE),
                List.of(ent("anio", "Año académico", String.valueOf(LocalDate.now().getYear())), fecha("desde", "Desde", hoy(0)),
                        fecha("hasta", "Hasta", hoy(30)), lista("feriados", "Feriados (fechas AAAA-MM-DD separadas por coma)", "")),
                e -> {
                    GestorCalendarioAcademico cal = new GestorCalendarioAcademico(e.ent("anio"));
                    int n = 1;
                    for (String f : e.items("feriados")) {
                        try {
                            cal.registrarEvento(new GestorCalendarioAcademico.EventoAcademico("F" + n++, "Feriado", LocalDate.parse(f),
                                    GestorCalendarioAcademico.TipoEvento.FERIADO_NACIONAL));
                        } catch (java.time.format.DateTimeParseException x) {
                            throw new IllegalArgumentException("Feriado con fecha no válida: " + f);
                        }
                    }
                    LocalDate d = e.fecha("desde"), h = e.fecha("hasta");
                    if (d.isAfter(h)) throw new IllegalArgumentException("«Desde» debe ser anterior a «Hasta».");
                    return "Días hábiles (lunes a viernes, sin feriados): " + cal.contarDiasHabilesEnRango(d, h)
                            + "\nFeriados considerados: " + cal.getEventos().size();
                }));

        // ---------- Docentes ----------
        l.add(herramienta("carga-docente", DOCENTES, "Carga docente", "Detecta sobrecarga de horas y secciones.",
                roles(DIRECTOR, SECRETARIA),
                List.of(ent("horas", "Horas semanales", "30"), ent("secciones", "Secciones", "5"), ent("estudiantes", "Estudiantes", "150"),
                        op("contrato", "Contrato", CalculadorCargaDocente.ModalidadContrato.class)),
                e -> {
                    CalculadorCargaDocente.EvaluacionCarga r = CalculadorCargaDocente.evaluar(e.ent("horas"), e.ent("secciones"),
                            e.ent("estudiantes"), e.enumerado(CalculadorCargaDocente.ModalidadContrato.class, "contrato"));
                    return "Estado: " + r.estadoCarga() + "\nHoras: " + r.totalHorasSemanales() + "   Secciones: " + r.totalSecciones()
                            + "\nEstudiantes por sección: " + r.promedioEstudiantesPorSeccion()
                            + "\nSobrecarga de horas: " + si(r.sobrecargaHoras()) + "   Sobrecarga de secciones: " + si(r.sobrecargaSecciones());
                }));

        l.add(herramienta("evaluacion-docente", DOCENTES, "Evaluación docente", "Puntaje y valoración cualitativa del desempeño.",
                roles(DIRECTOR),
                List.of(num("dominio", "Dominio del tema (1-5)", "4.5"), num("puntualidad", "Puntualidad (1-5)", "4"),
                        num("metodologia", "Metodología (1-5)", "4.2"), num("relacion", "Relación con estudiantes (1-5)", "4.8")),
                e -> {
                    double p = CalculadorEvaluacionDocente.calcularPuntajeTotal(new CalculadorEvaluacionDocente.EvaluacionDocente(
                            e.dbl("dominio"), e.dbl("puntualidad"), e.dbl("metodologia"), e.dbl("relacion")));
                    return "Puntaje: " + p + " / 5\nValoración: " + CalculadorEvaluacionDocente.calificarCualitativo(p);
                }));

        l.add(herramienta("titulo-docente", DOCENTES, "Título del docente", "Valida el registro del título universitario.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("registro", "Registro (TIT-AAAA-NNNN)", "TIT-2026-1234"), texto("titulo", "Título obtenido", "Licenciatura en Educación"),
                        texto("universidad", "Universidad", "UNEV"), ent("anio", "Año de graduación", "2018")),
                e -> "Acreditación: " + (ValidadorTituloDocente.esAcreditacionValida(new ValidadorTituloDocente.AcreditacionDocente(
                        e.txt("registro"), e.txt("titulo"), e.txt("universidad"), e.ent("anio"))) ? "VÁLIDA" : "NO VÁLIDA")
                        + "\nRegistro con formato correcto: " + si(ValidadorTituloDocente.esNumeroRegistroValido(e.txt("registro")))));

        l.add(herramienta("reunion-consejo", DOCENTES, "Reunión de consejo", "Quórum y acta resumida de una reunión de docentes.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (CONS-…)", "CONS-001"), op("tipo", "Tipo", GestorReunionConsejo.TipoReunion.class),
                        fecha("fecha", "Fecha", hoy(7)), hora("hora", "Hora", "15:00"), ent("quorum", "Quórum mínimo", "3"),
                        lista("convocados", "Docentes convocados", "D-1, D-2, D-3, D-4"), lista("asistentes", "Docentes presentes", "D-1, D-2, D-3")),
                e -> {
                    GestorReunionConsejo r = new GestorReunionConsejo(e.txt("codigo"), e.enumerado(GestorReunionConsejo.TipoReunion.class, "tipo"),
                            LocalDateTime.of(e.fecha("fecha"), e.hora("hora")), e.ent("quorum"));
                    e.items("convocados").forEach(r::convocar);
                    e.items("asistentes").forEach(r::registrarAsistencia);
                    boolean quorum = r.hayQuorum();
                    if (quorum) r.iniciarReunion();
                    return "Quórum: " + (quorum ? "se cumple" : "no se cumple") + "\nEstatus: " + r.getEstatus() + "\n" + r.generarActaResumen();
                }));

        // ---------- Bienestar y seguridad ----------
        l.add(herramienta("excusa", BIENESTAR, "Excusa de inasistencia", "Evalúa si una excusa es válida y si habilita reprogramar el examen.",
                roles(PADRE, SECRETARIA, DIRECTOR, ESTUDIANTE),
                List.of(op("tipo", "Tipo de excusa", ValidadorExcusaEscolar.TipoExcusa.class), fecha("inasistencia", "Fecha de la inasistencia", hoy(-2)),
                        fecha("presentacion", "Fecha de presentación", hoy(0)), sn("comprobante", "Adjunta comprobante", true)),
                e -> {
                    ValidadorExcusaEscolar.EvaluacionExcusa r = ValidadorExcusaEscolar.evaluar(
                            e.enumerado(ValidadorExcusaEscolar.TipoExcusa.class, "tipo"), e.fecha("inasistencia"), e.fecha("presentacion"), e.sn("comprobante"));
                    return "Excusa válida: " + si(r.esValida()) + "\nHabilita reprogramar examen: " + si(r.habilitaReprogramacionExamen()) + "\n" + r.dictamen();
                }));

        l.add(herramienta("comedor", BIENESTAR, "Comedor y alérgenos", "Comprueba si un menú es apto según las alergias del estudiante.",
                roles(SECRETARIA, PADRE, ESTUDIANTE),
                List.of(op("plan", "Plan alimentario", ValidadorComedorEscolar.PlanAlimentario.class), lista("alergias", "Alergias", "MANI, HUEVO"),
                        sn("supervision", "Requiere supervisión", true), lista("ingredientes", "Ingredientes del plato", "ARROZ, POLLO, VEGETALES")),
                e -> {
                    boolean apto = ValidadorComedorEscolar.esAptoMenu(new ValidadorComedorEscolar.FichaNutricional(
                            e.enumerado(ValidadorComedorEscolar.PlanAlimentario.class, "plan"), Set.copyOf(e.items("alergias")), e.sn("supervision")),
                            Set.copyOf(e.items("ingredientes")));
                    return "Menú apto: " + si(apto) + (apto ? "" : "\nSe detectó un alérgeno en el plato. No servir.");
                }));

        l.add(herramienta("retiro-estudiante", BIENESTAR, "Retiro de estudiante", "Verifica si una persona autorizada puede retirar a un alumno (ejemplo).",
                roles(SECRETARIA, PADRE, DIRECTOR),
                List.of(texto("nombre", "Nombre del autorizado", "María Pérez"), texto("parentesco", "Parentesco", "Tía"),
                        texto("cedula", "Cédula", "001-0000002-5"), texto("pin", "PIN registrado (4 a 6 dígitos)", "4821"),
                        sn("activo", "Autorización activa", true), texto("pinIngresado", "PIN presentado", "4821")),
                e -> {
                    ValidadorRetiroEstudiante.AutorizadoRetiro a = new ValidadorRetiroEstudiante.AutorizadoRetiro(
                            e.txt("nombre"), e.txt("parentesco"), e.txt("cedula"), e.txt("pin"), e.sn("activo"));
                    return "PIN con formato válido: " + si(ValidadorRetiroEstudiante.esPinValido(e.txt("pin")))
                            + "\nPuede retirar al estudiante: " + si(ValidadorRetiroEstudiante.puedeRetirar(a, e.txt("pinIngresado")))
                            + "\nSimulación: no se guarda ningún PIN.";
                }));

        l.add(herramienta("permiso-permanencia", BIENESTAR, "Permiso de permanencia", "Valida la permanencia de un estudiante después del horario regular.",
                roles(PADRE, SECRETARIA, DIRECTOR, PROFESOR),
                List.of(texto("codigo", "Código (PERM-…)", "PERM-001"), texto("estudiante", "Código del estudiante", "E-101"),
                        hora("hora", "Hora de salida", "18:30"), ent("dias", "Días consecutivos (1 a 5)", "2"),
                        op("motivo", "Motivo", ValidadorPermisoPermanencia.MotivoPermanencia.class), sn("tutor", "Autorizado por el tutor", true)),
                e -> {
                    ValidadorPermisoPermanencia.ResultadoValidacion r = ValidadorPermisoPermanencia.validar(new ValidadorPermisoPermanencia.SolicitudPermiso(
                            e.txt("codigo"), e.txt("estudiante"), e.hora("hora"), e.ent("dias"),
                            e.enumerado(ValidadorPermisoPermanencia.MotivoPermanencia.class, "motivo"), e.sn("tutor")));
                    return (r.aprobado() ? "Permiso aprobado" : "Permiso rechazado") + ": " + r.mensaje();
                }));

        l.add(herramienta("transporte", BIENESTAR, "Transporte escolar", "Valida la ruta, la parada y la autorización de los padres.",
                roles(SECRETARIA, PADRE, DIRECTOR),
                List.of(texto("ruta", "Ruta (RUTA-NN)", "RUTA-12"), ent("autobus", "Número de autobús", "5"), texto("parada", "Parada", "Parque central"),
                        op("turno", "Turno", "MATUTINO", "VESPERTINO"), sn("autorizacion", "Autorización de padres firmada", true)),
                e -> "Asignación: " + (ValidadorTransporteEscolar.esAsignacionValida(new ValidadorTransporteEscolar.AsignacionTransporte(
                        e.txt("ruta"), e.ent("autobus"), e.txt("parada"), e.txt("turno"), e.sn("autorizacion"))) ? "VÁLIDA" : "NO VÁLIDA")
                        + "\nCódigo de ruta correcto: " + si(ValidadorTransporteEscolar.esCodigoRutaValido(e.txt("ruta")))));

        l.add(codigo("enfermeria-codigo", BIENESTAR, "Código de atención de enfermería", "Valida el código de una atención de enfermería.",
                "ENF-2026-0001", "ENF-AAAA-NNNN", ValidadorEnfermeriaEscolar::esCodigoAtencionValido, roles(SECRETARIA, DIRECTOR, PROFESOR)));
        l.add(codigo("excursion-codigo", BIENESTAR, "Código de excursión", "Valida el código de una salida escolar.",
                "EXC-2026-001", "EXC-AAAA-NNN", ValidadorExcursionEscolar::esCodigoExcursionValido, roles(PROFESOR, DIRECTOR, SECRETARIA)));
        l.add(codigo("citacion-codigo", BIENESTAR, "Código de citación a padres", "Valida el código de una citación formal.",
                "CIT-2026-0001", "CIT-AAAA-NNNN", ValidadorCitacionPadres::esCodigoCitacionValido, roles(DIRECTOR, SECRETARIA)));

        // ---------- Administración ----------
        l.add(herramienta("finanzas", ADMINISTRACION, "Mensualidad y mora", "Descuentos por hermanos y pronto pago, y recargo por mora.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(num("monto", "Mensualidad (RD$)", "5000"), ent("hermanos", "Hermanos inscritos", "1"),
                        sn("pronto", "Pago anticipado", false), ent("meses", "Meses vencidos", "0")),
                e -> {
                    CalculadorFinanzasEscolares.EstadoCuentaEstudiante c = CalculadorFinanzasEscolares.calcularCuota(
                            e.dbl("monto"), e.ent("hermanos"), e.sn("pronto"), e.ent("meses"));
                    return "Monto base: RD$ " + c.montoBase() + "\nDescuento: RD$ " + c.descuentoAplicado() + "\nRecargo por mora: RD$ " + c.recargoMora()
                            + "\nSaldo a pagar: RD$ " + c.saldoFinalPagar() + "\nAl día: " + si(c.alDia());
                }));

        l.add(herramienta("inventario", ADMINISTRACION, "Inventario escolar", "Valor total y artículos deteriorados.",
                roles(SECRETARIA, DIRECTOR),
                List.of(lista("articulos", "Una por línea: código;descripción;categoría;cantidad;valor;estado",
                        "INV-001;Pupitre;MOBILIARIO;40;1500;BUENO\nINV-002;Proyector;EQUIPO_TECNOLOGICO;2;18000;DETERIORADO")),
                e -> {
                    GestorInventarioEscolar inv = new GestorInventarioEscolar();
                    for (String linea : e.lineas("articulos")) {
                        String[] p = linea.split(";");
                        if (p.length != 6) throw new IllegalArgumentException("Formato de línea no válido: " + linea);
                        try {
                            inv.registrarArticulo(new GestorInventarioEscolar.ArticuloInventario(p[0].trim(), p[1].trim(),
                                    GestorInventarioEscolar.CategoriaArticulo.valueOf(p[2].trim()), Integer.parseInt(p[3].trim()),
                                    new BigDecimal(p[4].trim().replace(',', '.')), GestorInventarioEscolar.EstadoArticulo.valueOf(p[5].trim())));
                        } catch (NumberFormatException x) {
                            throw new IllegalArgumentException("Cantidad o valor no numéricos en: " + linea);
                        }
                    }
                    return "Artículos: " + inv.totalArticulos() + "\nValor total: RD$ " + inv.calcularValorTotalInventario()
                            + "\nEn deterioro o dados de baja: " + inv.obtenerArticulosDeterioro().size();
                }));

        l.add(herramienta("banco-libros", ADMINISTRACION, "Banco de libros", "Indica si corresponde cobrar reposición de un libro.",
                roles(SECRETARIA, PROFESOR),
                List.of(op("entrega", "Estado al entregar", GestorBancoLibrosTexto.EstadoFisicoLibro.class),
                        op("devolucion", "Estado al devolver", GestorBancoLibrosTexto.EstadoFisicoLibro.class), sn("devuelto", "Fue devuelto", true)),
                e -> "Cobrar reposición: " + si(GestorBancoLibrosTexto.requiereCobroReposicion(
                        e.enumerado(GestorBancoLibrosTexto.EstadoFisicoLibro.class, "entrega"),
                        e.enumerado(GestorBancoLibrosTexto.EstadoFisicoLibro.class, "devolucion"), e.sn("devuelto")))));

        l.add(herramienta("prestamo-dispositivo", ADMINISTRACION, "Préstamo de dispositivos", "Mora y días de retraso en la devolución de tablets o laptops.",
                roles(SECRETARIA, PROFESOR, ESTUDIANTE),
                List.of(fecha("esperada", "Fecha de devolución esperada", hoy(-3)), fecha("actual", "Fecha de hoy", hoy(0))),
                e -> "En mora: " + si(ValidadorPrestamoDispositivo.estaEnMora(e.fecha("esperada"), e.fecha("actual")))
                        + "\nDías de retraso: " + ValidadorPrestamoDispositivo.diasRetraso(e.fecha("esperada"), e.fecha("actual"))
                        + "\nPlazo máximo de préstamo: " + ValidadorPrestamoDispositivo.PLAZO_MAXIMO_PRESTAMO_DIAS + " días"));

        l.add(herramienta("transferencia", ADMINISTRACION, "Transferencia escolar", "Valida la solicitud de traslado a otro centro.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(texto("codigo", "Código (TRF-AAAA-XXXXX)", "TRF-2026-AB123"), texto("origen", "Centro de origen", "Centro Educativo A"),
                        texto("destino", "Centro de destino", "Centro Educativo B"), texto("motivo", "Motivo", "Cambio de residencia"),
                        sn("paz", "Paz y salvo financiero", true), sn("record", "Récord de notas anexo", true)),
                e -> "Solicitud: " + (ValidadorTransferenciaEscolar.esSolicitudValida(new ValidadorTransferenciaEscolar.SolicitudTransferencia(
                        e.txt("codigo"), e.txt("origen"), e.txt("destino"), e.txt("motivo"), e.sn("paz"), e.sn("record"))) ? "VÁLIDA" : "NO VÁLIDA")
                        + "\nCódigo con formato correcto: " + si(ValidadorTransferenciaEscolar.esCodigoTransferenciaValido(e.txt("codigo")))));

        l.add(codigo("admision-codigo", ADMINISTRACION, "Código de solicitud de admisión", "Valida el código de una solicitud de nuevo ingreso.",
                "ADM-2026-00001", "ADM-AAAA-NNNNN", ValidadorAdmisionNuevoIngreso::esCodigoSolicitudValido, roles(SECRETARIA, DIRECTOR)));

        // ---------- Familia y comunidad ----------
        l.add(herramienta("escuela-padres", FAMILIA, "Escuela de padres", "Cumplimiento del compromiso familiar de talleres.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(ent("asistidos", "Talleres a los que asistió", "2")),
                e -> {
                    int n = Math.max(0, Math.min(50, e.ent("asistidos")));
                    List<GestorEscuelaParaPadres.AsistenciaTaller> t = new ArrayList<>();
                    for (int i = 1; i <= n; i++) t.add(new GestorEscuelaParaPadres.AsistenciaTaller("Taller " + i, "", true));
                    return "Cumple el compromiso familiar: " + si(GestorEscuelaParaPadres.cumpleCompromisoFamiliar(t))
                            + "\nMínimo requerido por ciclo: " + GestorEscuelaParaPadres.TALLERES_MINIMOS_CICLO + " talleres";
                }));

        l.add(herramienta("club", FAMILIA, "Clubes extracurriculares", "Comprueba el límite de clubes y las horas de participación.",
                roles(ESTUDIANTE, PROFESOR, PADRE),
                List.of(ent("clubes", "Clubes actuales del estudiante", "1"), ent("horas", "Horas semanales en el club", "3")),
                e -> "Puede inscribirse en otro club: " + si(ValidadorClubExtracurricular.puedeInscribirClub(e.ent("clubes")))
                        + " (máximo " + ValidadorClubExtracurricular.MAX_CLUBES_POR_ESTUDIANTE + ")"
                        + "\nHoras válidas: " + si(ValidadorClubExtracurricular.sonHorasValidas(e.ent("horas")))));

        l.add(herramienta("voto-estudiantil", FAMILIA, "Voto estudiantil", "Valida un voto dentro del período de elecciones.",
                roles(ESTUDIANTE, PROFESOR, DIRECTOR),
                List.of(texto("votante", "Código del votante", "SIGE-2026-12345"), texto("plancha", "Plancha", "PLANCHA-A"),
                        fecha("fecha", "Fecha del voto", hoy(0)), fecha("inicio", "Inicio de elecciones", hoy(-1)), fecha("fin", "Fin de elecciones", hoy(1))),
                e -> "Voto válido: " + si(ValidadorVotoEstudiantil.esVotoValido(
                        new ValidadorVotoEstudiantil.VotoEmitido(e.txt("votante"), e.txt("plancha"), e.fecha("fecha")), e.fecha("inicio"), e.fecha("fin")))));

        l.add(codigo("egresado-codigo", FAMILIA, "Código de egresado", "Valida el código de la red de egresados.",
                "ALM-2026-0001", "ALM-AAAA-NNNN", ValidadorRedEgresados::esCodigoEgresadoValido, roles(SECRETARIA, DIRECTOR)));
        l.add(codigo("publicacion-codigo", FAMILIA, "Código de publicación estudiantil", "Valida el código de un artículo del periódico escolar.",
                "PUB-ABC-2026-001", "PUB-XXX-AAAA-NNN", GestorPublicacionEscolar::esCodigoPublicacionValido, roles(PROFESOR, ESTUDIANTE, SECRETARIA)));

        // ---------- Documentos y códigos ----------
        l.add(herramienta("carnet", DIGITAL, "Carnet digital con QR", "Genera y analiza el contenido del código QR del carnet.",
                roles(SECRETARIA, DIRECTOR, ESTUDIANTE, PADRE),
                List.of(texto("cue", "Código único del estudiante", "SIGE-2026-12345"), ent("anio", "Año de vigencia", String.valueOf(LocalDate.now().getYear())),
                        texto("firma", "Firma (6 a 12 letras o números)", "ABC123XYZ")),
                e -> {
                    String payload = ValidadorCarnetInteligente.generarPayloadQr(e.txt("cue"), e.ent("anio"), e.txt("firma").toUpperCase());
                    ValidadorCarnetInteligente.CarnetDigital c = ValidadorCarnetInteligente.analizar(payload, LocalDate.now().getYear());
                    return "Contenido del QR: " + payload + "\nFormato válido: " + si(ValidadorCarnetInteligente.esPayloadValido(payload))
                            + "\nVigente este año: " + si(c.estaVigente());
                }));

        l.add(herramienta("casillero", DIGITAL, "Casillero escolar", "Genera el código de un casillero por pabellón.",
                roles(SECRETARIA, ESTUDIANTE),
                List.of(texto("pabellon", "Pabellón (una letra)", "B"), ent("numero", "Número de casillero", "12")),
                e -> {
                    String p = e.txt("pabellon");
                    if (p.length() != 1 || !Character.isLetter(p.charAt(0))) throw new IllegalArgumentException("El pabellón debe ser una sola letra.");
                    String c = ValidadorCasilleroEscolar.generarCodigo(p.charAt(0), e.ent("numero"));
                    return "Código del casillero: " + c + "\nFormato válido: " + si(ValidadorCasilleroEscolar.esCodigoCasilleroValido(c));
                }));

        l.add(herramienta("firma-digital", DIGITAL, "Documento certificado", "Certificación con código de integridad y enlace de verificación.",
                roles(SECRETARIA, DIRECTOR),
                List.of(texto("codigo", "Código (DOC-XXXX-XXXX-XXXX)", "DOC-AB12-CD34-EF56"), texto("tipo", "Tipo de documento", "BOLETIN"),
                        texto("matricula", "Matrícula del estudiante", "2026-0001"), texto("hash", "Hash de seguridad", "A1B2C3")),
                e -> {
                    ValidadorFirmaDigitalDocumento.DocumentoCertificado d = ValidadorFirmaDigitalDocumento.certificar(
                            e.txt("codigo"), e.txt("tipo"), e.txt("matricula"), e.txt("hash"));
                    return "Documento: " + d.codigoDocumento() + " (" + d.tipoDocumento() + ")\nVerificación: " + d.urlVerificacion()
                            + "\nCódigo con formato correcto: " + si(ValidadorFirmaDigitalDocumento.esCodigoValido(d.codigoDocumento()));
                }));

        l.add(codigo("laboratorio-mac", DIGITAL, "Equipo de laboratorio (MAC)", "Valida la dirección MAC de un equipo de la sala de cómputo.",
                "AA:BB:CC:DD:EE:FF", "seis pares hexadecimales separados por «:» o «-»", ValidadorLaboratorioInformatica::esDireccionMacValida,
                roles(PROFESOR, DIRECTOR)));

        // ---------- Nuevas herramientas vinculadas a roles (Académico) ----------
        l.add(herramienta("tutoria-pares", ACADEMICO, "Tutoría entre pares", "Valida asignaciones de estudiantes mentores y tutorados.",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (TUT-AAAA-NNNN)", "TUT-2026-0001"), texto("tutor", "CUE del tutor", "SIGE-2026-00010"),
                        texto("tutorado", "CUE del tutorado", "SIGE-2026-00099"), texto("asignatura", "Asignatura", "Física"),
                        num("indice", "Índice del tutor", "92.50"), ent("activos", "Tutorados activos", "1"),
                        ent("sesiones", "Sesiones semanales (1-4)", "2")),
                e -> {
                    var r = ValidadorTutoriaPares.validar(new ValidadorTutoriaPares.AsignacionTutoria(
                            e.txt("codigo"), e.txt("tutor"), e.txt("tutorado"), e.txt("asignatura"),
                            e.dec("indice"), e.ent("activos"), e.ent("sesiones")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("reserva-laboratorio", ACADEMICO, "Reserva de laboratorio", "Registra reservas de laboratorio sin solapamientos.",
                roles(PROFESOR, DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (RES-AAAA-NNNN)", "RES-2026-0001"), texto("lab", "Laboratorio", "LAB-QUIMICA"),
                        texto("docente", "Código docente", "DOC-10"), fecha("fecha", "Fecha", hoy(1)),
                        hora("inicio", "Hora inicio", "09:00"), hora("fin", "Hora fin", "11:00"),
                        ent("estudiantes", "Estudiantes", "24"), ent("capacidad", "Capacidad del laboratorio", "30")),
                e -> {
                    var g = new GestorReservaLaboratorio(e.ent("capacidad"));
                    boolean ok = g.registrarReserva(new GestorReservaLaboratorio.Reserva(
                            e.txt("codigo"), e.txt("lab"), e.txt("docente"), e.fecha("fecha"),
                            e.hora("inicio"), e.hora("fin"), e.ent("estudiantes")));
                    return "Reserva: " + (ok ? "REGISTRADA" : "RECHAZADA (supera capacidad o hay conflicto)");
                }));

        l.add(herramienta("convenio-pasantia", ACADEMICO, "Convenio de pasantía", "Valida convenios técnico-profesionales con empresas.",
                roles(DIRECTOR, SECRETARIA, PROFESOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (PAS-AAAA-NNNN)", "PAS-2026-0012"), texto("cue", "CUE del estudiante", "SIGE-2026-00201"),
                        texto("empresa", "Empresa receptora", "Tecnología Caribe"), texto("tutor", "Tutor empresarial", "Ing. Carlos Méndez"),
                        ent("horas", "Horas pactadas (120-480)", "240"), fecha("inicio", "Fecha inicio", hoy(1)),
                        fecha("fin", "Fecha fin", hoy(90)), sn("seguro", "Seguro escolar activo", true)),
                e -> {
                    var r = ValidadorConvenioPasantia.validar(new ValidadorConvenioPasantia.ConvenioPasantia(
                            e.txt("codigo"), e.txt("cue"), e.txt("empresa"), e.txt("tutor"),
                            e.ent("horas"), e.fecha("inicio"), e.fecha("fin"), e.sn("seguro")));
                    return (r.aprobado() ? "Aprobado" : "Rechazado") + ": " + r.mensaje();
                }));

        l.add(herramienta("olimpiada-academica", ACADEMICO, "Olimpiada académica", "Valida inscripciones a competencias académicas.",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (OLI-AAAA-NNNN)", "OLI-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00100"),
                        op("area", "Área", ValidadorOlimpiadaAcademica.AreaOlimpiada.class), num("promedio", "Promedio en el área", "91.00"),
                        ent("grado", "Grado (1-12)", "10"), sn("aval", "Aval docente", true)),
                e -> {
                    var r = ValidadorOlimpiadaAcademica.validar(new ValidadorOlimpiadaAcademica.InscripcionOlimpiada(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(ValidadorOlimpiadaAcademica.AreaOlimpiada.class, "area"),
                            e.dec("promedio"), e.ent("grado"), e.sn("aval")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("meta-lectura", ACADEMICO, "Meta anual de lectura", "Calcula avance lector y clasifica el hábito de lectura.",
                roles(PROFESOR, ESTUDIANTE, PADRE),
                List.of(ent("leidos", "Libros leídos", "6"), ent("meta", "Meta anual de libros", "10")),
                e -> {
                    var r = CalculadorMetaLecturaEscolar.calcular(e.ent("leidos"), e.ent("meta"));
                    return "Avance: " + r.porcentajeAvance() + " %\nNivel lector: " + r.nivel();
                }));

        // ---------- Docentes ----------
        l.add(herramienta("bono-puntualidad", DOCENTES, "Bono de puntualidad docente", "Calcula incentivo mensual por asistencia perfecta.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("docente", "Código docente", "DOC-101"), num("salario", "Salario base (RD$)", "40000"),
                        ent("laborables", "Días laborables", "22"), ent("asistidos", "Días asistidos", "22"),
                        ent("tardanzas", "Tardanzas", "0"), ent("ausencias", "Ausencias injustificadas", "0")),
                e -> {
                    var r = CalculadorBonoPuntualidadDocente.calcular(new CalculadorBonoPuntualidadDocente.RegistroMensualDocente(
                            e.txt("docente"), e.dec("salario"), e.ent("laborables"), e.ent("asistidos"),
                            e.ent("tardanzas"), e.ent("ausencias")));
                    return "Nivel: " + r.nivel() + "\nPorcentaje: " + r.porcentajeAplicado() + " %\nBono: RD$ " + r.montoBono();
                }));

        l.add(herramienta("asistencia-docente", DOCENTES, "Asistencia mensual docente", "Porcentaje de asistencia y estado de cumplimiento.",
                roles(DIRECTOR, SECRETARIA),
                List.of(ent("programados", "Días programados", "20"), ent("asistidos", "Días asistidos", "19")),
                e -> {
                    var r = CalculadorAsistenciaDocente.calcular(e.ent("programados"), e.ent("asistidos"));
                    return "Asistencia: " + r.porcentajeAsistencia() + " %\nInasistencias: " + r.inasistenciasTotales()
                            + "\nEstado: " + r.estado();
                }));

        l.add(herramienta("servicio-comunitario-docente", DOCENTES, "Extensión docente", "Acredita horas de servicio comunitario del profesorado.",
                roles(DIRECTOR, PROFESOR),
                List.of(texto("codigo", "Código (EXT-AAAA-NNNN)", "EXT-2026-0001"), texto("docente", "Código docente", "DOC-10"),
                        texto("actividad", "Actividad", "Alfabetización comunitaria"), ent("horas", "Horas acumuladas", "24"),
                        sn("evidencia", "Evidencia entregada", true)),
                e -> {
                    var r = ValidadorServicioComunitarioDocente.validar(new ValidadorServicioComunitarioDocente.RegistroExtensionDocente(
                            e.txt("codigo"), e.txt("docente"), e.txt("actividad"), e.ent("horas"), e.sn("evidencia")));
                    return "Acreditado: " + si(r.acreditado()) + "\nHoras restantes: " + r.horasRestantes() + "\n" + r.mensaje();
                }));

        // ---------- Bienestar y seguridad ----------
        l.add(herramienta("seguro-escolar", BIENESTAR, "Seguro escolar", "Verifica vigencia y cobertura mínima de pólizas.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Póliza (SEG-AAAA-NNNNN)", "SEG-2026-00412"), texto("cue", "CUE del estudiante", "SIGE-2026-00045"),
                        op("cobertura", "Cobertura", ValidadorSeguroEscolar.Cobertura.class), fecha("inicio", "Inicio", hoy(-30)),
                        fecha("vencimiento", "Vencimiento", hoy(300)), num("monto", "Monto cobertura (RD$)", "150000"),
                        fecha("referencia", "Fecha de consulta", hoy(0))),
                e -> {
                    var r = ValidadorSeguroEscolar.validar(new ValidadorSeguroEscolar.PolizaSeguro(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(ValidadorSeguroEscolar.Cobertura.class, "cobertura"),
                            e.fecha("inicio"), e.fecha("vencimiento"), e.dec("monto")), e.fecha("referencia"));
                    return "Vigente: " + si(r.vigente()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("indice-disciplinario", BIENESTAR, "Índice disciplinario", "Puntaje de convivencia semestral con méritos y faltas.",
                roles(DIRECTOR, PROFESOR, ESTUDIANTE, PADRE),
                List.of(ent("meritos", "Méritos cívicos", "2"), ent("leves", "Amonestaciones leves", "1"),
                        ent("graves", "Faltas graves", "0"), ent("suspensiones", "Suspensiones", "0")),
                e -> {
                    var r = CalculadorIndiceDisciplinario.calcular(new CalculadorIndiceDisciplinario.RegistroDisciplinario(
                            e.ent("meritos"), e.ent("leves"), e.ent("graves"), e.ent("suspensiones")));
                    return "Puntaje: " + r.puntaje() + " / 100\nEstatus: " + r.estatus();
                }));

        l.add(herramienta("salida-anticipada", BIENESTAR, "Salida anticipada", "Autoriza el retiro de un estudiante antes del cierre.",
                roles(SECRETARIA, DIRECTOR, PROFESOR, PADRE),
                List.of(texto("codigo", "Código (SAL-AAAA-NNNN)", "SAL-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00050"),
                        hora("hora", "Hora de salida", "11:30"), op("motivo", "Motivo", ValidadorPermisoSalidaAnticipada.MotivoSalida.class),
                        sn("autorizado", "Autorizado por padre/tutor", true), texto("retira", "Persona que retira", "Ana López")),
                e -> {
                    var r = ValidadorPermisoSalidaAnticipada.validar(new ValidadorPermisoSalidaAnticipada.SolicitudSalida(
                            e.txt("codigo"), e.txt("cue"), e.hora("hora"),
                            e.enumerado(ValidadorPermisoSalidaAnticipada.MotivoSalida.class, "motivo"),
                            e.sn("autorizado"), e.txt("retira")));
                    return (r.autorizada() ? "Autorizada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("protocolo-simulacro", BIENESTAR, "Protocolo de simulacro", "Evalúa tiempos y rutas en simulacros de evacuación.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (SIM-AAAA-NNNN)", "SIM-2026-0001"),
                        op("tipo", "Tipo", ValidadorProtocoloSimulacro.TipoSimulacro.class),
                        ent("segundos", "Tiempo evacuación (seg)", "145"), ent("participantes", "Participantes", "420"),
                        sn("despejadas", "Rutas despejadas", true)),
                e -> {
                    var r = ValidadorProtocoloSimulacro.evaluar(new ValidadorProtocoloSimulacro.RegistroSimulacro(
                            e.txt("codigo"), e.enumerado(ValidadorProtocoloSimulacro.TipoSimulacro.class, "tipo"),
                            e.ent("segundos"), e.ent("participantes"), e.sn("despejadas")));
                    return "Exitoso: " + si(r.exitoso()) + "\n" + r.dictamen();
                }));

        // ---------- Administración ----------
        l.add(herramienta("mantenimiento-infraestructura", ADMINISTRACION, "Mantenimiento de infraestructura", "Valida órdenes de reparación y tope directivo.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (MNT-AAAA-NNNN)", "MNT-2026-0010"),
                        op("area", "Área", ValidadorMantenimientoInfraestructura.AreaCampus.class),
                        texto("ubicacion", "Ubicación", "Pabellón B - Aula 204"),
                        texto("descripcion", "Descripción", "Reemplazo de luminarias LED dañadas"),
                        op("prioridad", "Prioridad", ValidadorMantenimientoInfraestructura.Prioridad.class),
                        fecha("fecha", "Fecha de reporte", hoy(0)), num("costo", "Costo estimado (RD$)", "18000")),
                e -> {
                    BigDecimal costo = e.dec("costo");
                    var r = ValidadorMantenimientoInfraestructura.validar(new ValidadorMantenimientoInfraestructura.SolicitudMantenimiento(
                            e.txt("codigo"), e.enumerado(ValidadorMantenimientoInfraestructura.AreaCampus.class, "area"),
                            e.txt("ubicacion"), e.txt("descripcion"),
                            e.enumerado(ValidadorMantenimientoInfraestructura.Prioridad.class, "prioridad"),
                            e.fecha("fecha"), costo));
                    return (r.valida() ? "Orden válida" : "Orden inválida") + ": " + r.mensaje()
                            + "\nRequiere aprobación directiva: " + si(ValidadorMantenimientoInfraestructura.requiereAprobacionDirectiva(costo));
                }));

        l.add(herramienta("presupuesto-departamento", ADMINISTRACION, "Presupuesto por departamento", "Calcula ejecución, disponible y alerta de sobregiro.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (PRES-…)", "PRES-CIENCIAS"), num("asignado", "Monto asignado (RD$)", "100000"),
                        lista("gastos", "Una por línea: código;concepto;monto", "P-01;Reactivos;60000\nP-02;Cristalería;30000")),
                e -> {
                    List<CalculadorPresupuestoDepartamento.PartidaGasto> gastos = new ArrayList<>();
                    for (String linea : e.lineas("gastos")) {
                        String[] p = linea.split(";");
                        if (p.length != 3) throw new IllegalArgumentException("Formato no válido: " + linea);
                        gastos.add(new CalculadorPresupuestoDepartamento.PartidaGasto(
                                p[0].trim(), p[1].trim(), new BigDecimal(p[2].trim().replace(',', '.'))));
                    }
                    var r = CalculadorPresupuestoDepartamento.evaluar(e.txt("codigo"), e.dec("asignado"), gastos);
                    return "Ejecutado: RD$ " + r.ejecutado() + "\nDisponible: RD$ " + r.disponible()
                            + "\nEjecución: " + r.porcentajeEjecucion() + " %\nEstado: " + r.estado();
                }));

        l.add(herramienta("auditoria-expediente", ADMINISTRACION, "Auditoría de expediente", "Verifica documentos entregados y porcentaje de cumplimiento.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (AUD-…)", "AUD-2026-01"),
                        lista("documentos", "Documentos entregados (separados por coma)", "ACTA_NACIMIENTO, CERTIFICADO_SALUD, FOTO_CARNET")),
                e -> {
                    Set<ValidadorAuditoriaExpediente.DocumentoRequerido> docs = java.util.EnumSet.noneOf(ValidadorAuditoriaExpediente.DocumentoRequerido.class);
                    for (String item : e.items("documentos")) {
                        docs.add(ValidadorAuditoriaExpediente.DocumentoRequerido.valueOf(item.toUpperCase(java.util.Locale.ROOT)));
                    }
                    var r = ValidadorAuditoriaExpediente.auditar(e.txt("codigo"), docs);
                    return "Completo: " + si(r.completo()) + "\nCumplimiento: " + r.porcentajeCumplimiento() + " %\nFaltantes: " + r.faltantes();
                }));

        l.add(herramienta("descuento-beca-familiar", ADMINISTRACION, "Descuento beca y hermanos", "Combina beca académica y descuento familiar con tope.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(num("monto", "Matrícula (RD$)", "10000"), num("beca", "Porcentaje de beca (%)", "50"),
                        ent("hermanos", "Hermanos inscritos", "2")),
                e -> {
                    var r = CalculadorDescuentoBecaFamiliar.calcular(e.dec("monto"), e.dec("beca"), e.ent("hermanos"));
                    return "Descuento total: " + r.porcentajeDescuentoTotal() + " %\nMonto descontado: RD$ " + r.montoDescontado()
                            + "\nFinal a pagar: RD$ " + r.montoFinalPagar();
                }));

        l.add(herramienta("aula-audiovisual", ADMINISTRACION, "Préstamo aula audiovisual", "Valida reservas de salón de actos y equipo técnico.",
                roles(SECRETARIA, DIRECTOR, PROFESOR),
                List.of(texto("codigo", "Código (AUDV-AAAA-NNNN)", "AUDV-2026-0001"), texto("sala", "Sala", "Salón Magno"),
                        fecha("fecha", "Fecha", hoy(5)), ent("asistentes", "Asistentes estimados", "80"),
                        ent("capacidad", "Capacidad de la sala", "100"),
                        op("equipo", "Equipo requerido", GestorPrestamoAulaAudiovisual.EquipoRequerido.class),
                        sn("tecnico", "Requiere técnico", true)),
                e -> {
                    var r = GestorPrestamoAulaAudiovisual.validar(new GestorPrestamoAulaAudiovisual.SolicitudAudiovisual(
                            e.txt("codigo"), e.txt("sala"), e.fecha("fecha"), e.ent("asistentes"), e.ent("capacidad"),
                            e.enumerado(GestorPrestamoAulaAudiovisual.EquipoRequerido.class, "equipo"), e.sn("tecnico")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        // ---------- Familia y comunidad ----------
        l.add(herramienta("evento-cultural", FAMILIA, "Evento cultural", "Controla aforo e inscripciones a eventos institucionales.",
                roles(DIRECTOR, SECRETARIA, PROFESOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (EVT-AAAA-NNNN)", "EVT-2026-0005"), texto("nombre", "Nombre del evento", "Festival de Poesía"),
                        op("categoria", "Categoría", GestorEventoCultural.CategoriaEvento.class), fecha("fecha", "Fecha", hoy(15)),
                        ent("aforo", "Aforo máximo", "50"), texto("participante", "Participante a inscribir", "SIGE-2026-00010")),
                e -> {
                    var ev = new GestorEventoCultural(e.txt("codigo"), e.txt("nombre"),
                            e.enumerado(GestorEventoCultural.CategoriaEvento.class, "categoria"), e.fecha("fecha"), e.ent("aforo"));
                    boolean ok = ev.inscribirParticipante(e.txt("participante"));
                    return "Inscrito: " + si(ok) + "\nCupos disponibles: " + ev.cuposDisponibles() + " / " + ev.getAforoMaximo();
                }));

        l.add(herramienta("encuesta-familiar", FAMILIA, "Encuesta de satisfacción", "Evalúa la satisfacción de padres y tutores (escala 1-5).",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (ENC-AAAA-NNNN)", "ENC-2026-0001"),
                        ent("c1", "Calidad de enseñanza (1-5)", "5"), ent("c2", "Comunicación escolar (1-5)", "5"),
                        ent("c3", "Seguridad e instalaciones (1-5)", "4"), ent("c4", "Atención administrativa (1-5)", "5")),
                e -> {
                    var r = ValidadorEncuestaSatisfaccionFamiliar.evaluar(new ValidadorEncuestaSatisfaccionFamiliar.RespuestaEncuesta(
                            e.txt("codigo"), e.ent("c1"), e.ent("c2"), e.ent("c3"), e.ent("c4")));
                    return "Promedio: " + r.promedio() + " / 5.00\nNivel: " + r.nivel();
                }));

        // ---------- Documentos y códigos ----------
        l.add(herramienta("certificado-participacion", DIGITAL, "Certificado de participación", "Valida el código y genera el resumen de certificación.",
                roles(SECRETARIA, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (CERT-AAAA-NNNN)", "CERT-2026-0042"),
                        texto("participante", "Participante", "Luis Gómez"), texto("actividad", "Actividad", "Feria de Robótica")),
                e -> ValidadorCertificadoParticipacion.generarResumen(e.txt("codigo"), e.txt("participante"), e.txt("actividad"))));

        // ---------- Complementos pendientes de vincular (10 reglas sin entrada previa) ----------
        l.add(herramienta("indice-asistencia-semestral", ACADEMICO, "Asistencia semestral", "Índice de asistencia (dos tardanzas equivalen a una falta).",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE, PADRE),
                List.of(ent("clases", "Total de clases", "100"), ent("ausencias", "Ausencias", "4"), ent("tardanzas", "Tardanzas", "6")),
                e -> {
                    var r = CalculadorIndiceAsistenciaSemestral.calcular(e.ent("clases"), e.ent("ausencias"), e.ent("tardanzas"));
                    return "Asistencia efectiva: " + r.porcentajeEfectivo() + " %\nFaltas equivalentes: " + r.faltasEquivalentes()
                            + "\nCondición: " + r.condicion();
                }));

        l.add(herramienta("inscripcion-nivelacion", ACADEMICO, "Inscripción a nivelación", "Valida cursos de nivelación (máximo 2 asignaturas).",
                roles(DIRECTOR, SECRETARIA, PROFESOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (NIV-AAAA-NNNN)", "NIV-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00123"),
                        lista("asignaturas", "Asignaturas (separadas por coma, 1 a 2)", "Matemática, Lengua"),
                        sn("autorizado", "Autorizado por dirección", true)),
                e -> {
                    var r = ValidadorInscripcionNivelacion.validar(new ValidadorInscripcionNivelacion.SolicitudNivelacion(
                            e.txt("codigo"), e.txt("cue"), e.items("asignaturas"), e.sn("autorizado")));
                    return (r.admitido() ? "Admitida" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("planificacion-semanal", DOCENTES, "Planificación semanal", "Verifica objetivos, actividades y evaluación de la semana.",
                roles(PROFESOR, DIRECTOR),
                List.of(texto("codigo", "Código (PLN-AAAA-NNNN)", "PLN-2026-0001"), texto("docente", "Código docente", "DOC-10"),
                        texto("asignatura", "Asignatura", "Matemática"), fecha("lunes", "Lunes de la semana", hoy(0)),
                        sn("objetivos", "Incluye objetivos", true), sn("actividades", "Incluye actividades", true),
                        sn("evaluacion", "Incluye evaluación", true)),
                e -> {
                    var r = GestorPlanificacionSemanal.validar(new GestorPlanificacionSemanal.PlanSemanal(
                            e.txt("codigo"), e.txt("docente"), e.txt("asignatura"), e.fecha("lunes"),
                            e.sn("objetivos"), e.sn("actividades"), e.sn("evaluacion")));
                    return (r.aprobado() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("capacitacion-docente", DOCENTES, "Capacitación docente", "Controla las 30 horas anuales de formación continua.",
                roles(DIRECTOR, PROFESOR),
                List.of(texto("codigo", "Código (CAP-AAAA-NNNN)", "CAP-2026-0001"), texto("docente", "Código docente", "DOC-10"),
                        texto("tema", "Tema", "Evaluación formativa"), ent("horas", "Horas acreditadas", "24"),
                        sn("certificado", "Certificado verificado", true)),
                e -> {
                    var r = ValidadorCapacitacionDocente.validar(new ValidadorCapacitacionDocente.RegistroCapacitacion(
                            e.txt("codigo"), e.txt("docente"), e.txt("tema"), e.ent("horas"), e.sn("certificado")));
                    return "Meta cumplida: " + si(r.cumpleMeta()) + "\nHoras faltantes: " + r.horasFaltantes() + "\n" + r.mensaje();
                }));

        l.add(herramienta("horas-suplencia", DOCENTES, "Horas de suplencia", "Calcula el pago por suplencias (recargo del 25 % en fin de semana).",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (SUP-AAAA-NNNN)", "SUP-2026-0001"), texto("docente", "Código docente", "DOC-10"),
                        ent("horas", "Horas cubiertas (1-40)", "8"), num("tarifa", "Tarifa por hora (RD$)", "450"),
                        sn("finSemana", "Fin de semana", false)),
                e -> {
                    var r = CalculadorHorasSuplenciaDocente.calcular(new CalculadorHorasSuplenciaDocente.RegistroSuplencia(
                            e.txt("codigo"), e.txt("docente"), e.ent("horas"), e.dec("tarifa"), e.sn("finSemana")));
                    return "Monto base: RD$ " + r.montoBase() + "\nRecargo: RD$ " + r.recargo() + "\nTotal a pagar: RD$ " + r.totalPagar();
                }));

        l.add(herramienta("indice-nutricional", BIENESTAR, "Índice nutricional", "IMC referencial para seguimiento preventivo (no es un diagnóstico).",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(num("peso", "Peso (kg)", "45.5"), num("estatura", "Estatura (m)", "1.52")),
                e -> {
                    var r = CalculadorIndiceNutricionalEscolar.calcular(e.dec("peso"), e.dec("estatura"));
                    return "IMC: " + r.imc() + "\nCategoría referencial: " + r.categoria()
                            + "\nEs solo una guía; consulte al personal de salud.";
                }));

        l.add(herramienta("control-visitantes", BIENESTAR, "Control de visitantes", "Autoriza el ingreso de visitantes en horario de atención.",
                roles(SECRETARIA, DIRECTOR),
                List.of(texto("codigo", "Código (VIS-AAAA-NNNN)", "VIS-2026-0001"), texto("nombre", "Nombre del visitante", "Visitante demo"),
                        texto("documento", "Documento de identidad", "000-0000000-0"), texto("visita", "Persona visitada", "Secretaría"),
                        hora("hora", "Hora de ingreso", "09:00"), sn("gafete", "Porta gafete", true)),
                e -> {
                    var r = ValidadorControlAccesoVisitante.validar(new ValidadorControlAccesoVisitante.RegistroVisita(
                            e.txt("codigo"), e.txt("nombre"), e.txt("documento"), e.txt("visita"), e.hora("hora"), e.sn("gafete")));
                    return (r.permitido() ? "Permitido" : "Denegado") + ": " + r.mensaje();
                }));

        l.add(herramienta("protocolo-acoso", BIENESTAR, "Protocolo de convivencia", "Prioriza reportes de acoso y define la ruta de atención.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (CONV-AAAA-NNNN)", "CONV-2026-0001"), texto("cue", "CUE del estudiante afectado", "SIGE-2026-00045"),
                        op("severidad", "Severidad", ValidadorProtocoloAcosoEscolar.Severidad.class),
                        texto("descripcion", "Descripción (mínimo 15 caracteres)", "Situación reportada por el docente de turno."),
                        sn("testigos", "Testigos identificados", true)),
                e -> {
                    var r = ValidadorProtocoloAcosoEscolar.evaluar(new ValidadorProtocoloAcosoEscolar.ReporteConvivencia(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(ValidadorProtocoloAcosoEscolar.Severidad.class, "severidad"),
                            e.txt("descripcion"), e.sn("testigos")));
                    return "Válido: " + si(r.valido()) + "\nIntervención inmediata: " + si(r.requiereIntervencionInmediata())
                            + "\nRuta: " + r.rutaAtencion();
                }));

        l.add(herramienta("cambio-seccion", ADMINISTRACION, "Cambio de sección", "Valida el traslado de un estudiante dentro del mismo grado.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (CMB-AAAA-NNNN)", "CMB-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00045"),
                        texto("origen", "Sección de origen", "A"), texto("destino", "Sección de destino", "B"),
                        ent("cupo", "Cupo disponible en destino", "3"), texto("motivo", "Motivo (mínimo 8 caracteres)", "Cambio de horario familiar")),
                e -> {
                    var r = ValidadorCambioSeccion.validar(new ValidadorCambioSeccion.SolicitudCambio(
                            e.txt("codigo"), e.txt("cue"), e.txt("origen"), e.txt("destino"), e.ent("cupo"), e.txt("motivo")));
                    return (r.aprobado() ? "Aprobado" : "Rechazado") + ": " + r.mensaje();
                }));

        l.add(herramienta("tasa-promocion", ADMINISTRACION, "Tasa de promoción", "Promoción, repitencia y deserción de un grado o cohorte.",
                roles(DIRECTOR, SECRETARIA),
                List.of(ent("promovidos", "Promovidos", "42"), ent("repitentes", "Repitentes", "5"), ent("retirados", "Retirados", "3")),
                e -> {
                    var r = CalculadorTasaPromocionGrado.calcular(e.ent("promovidos"), e.ent("repitentes"), e.ent("retirados"));
                    return "Matriculados: " + r.totalMatriculados() + "\nPromoción: " + r.tasaPromocion() + " %\nRepitencia: "
                            + r.tasaRepitencia() + " %\nDeserción: " + r.tasaDesercion() + " %";
                }));

        // ---------- Mejoras académicas (5) ----------
        l.add(herramienta("nota-necesaria", ACADEMICO, "Nota necesaria en el examen final", "Cuánto hay que sacar en el final para aprobar la asignatura.",
                roles(ESTUDIANTE, PADRE, PROFESOR, DIRECTOR),
                List.of(num("parcial1", "Nota del parcial 1 (0-100)", "72"), num("parcial2", "Nota del parcial 2 (0-100)", "65")),
                e -> {
                    var r = CalculadorNotaNecesaria.calcular(e.dbl("parcial1"), e.dbl("parcial2"));
                    String base = EscalaCalificaciones.descripcionFormula() + "\nNota mínima para aprobar: " + EscalaCalificaciones.NOTA_MINIMA_APROBAR;
                    return switch (r.situacion()) {
                        case YA_APROBADO -> "Ya tiene la asignatura aprobada con los parciales (cualquier nota en el final).\n" + base;
                        case POSIBLE -> "Necesita al menos " + r.notaNecesaria() + " en el examen final.\nCon 100 en el final llegaría a " + r.maximoPosible() + ".\n" + base;
                        case IMPOSIBLE -> "No alcanza aprobar solo con el final (haría falta " + r.notaNecesaria() + ").\nLo máximo posible es " + r.maximoPosible()
                                + ". Corresponde consultar la recuperación.\n" + base;
                    };
                }));

        l.add(herramienta("cuadro-honor", ACADEMICO, "Cuadro de honor", "Ordena a los mejores promedios con conducta limpia; los empates comparten puesto.",
                roles(PROFESOR, DIRECTOR, SECRETARIA),
                List.of(lista("estudiantes", "Una por línea: nombre;promedio;faltas de conducta",
                                "Ana Pérez;96.5;0\nLuis Gómez;94;1\nMaría Díaz;96.5;0\nJosé Ramos;88;0"),
                        num("minimo", "Promedio mínimo", "90"), ent("faltas", "Faltas de conducta permitidas", "0"), ent("cupos", "Puestos del cuadro", "3")),
                e -> {
                    List<CalculadorCuadroHonor.Aspirante> aspirantes = new ArrayList<>();
                    for (String linea : e.lineas("estudiantes")) {
                        String[] p = linea.split(";");
                        if (p.length != 3) throw new IllegalArgumentException("Formato de línea no válido: " + linea);
                        try {
                            aspirantes.add(new CalculadorCuadroHonor.Aspirante(p[0].trim(), new BigDecimal(p[1].trim().replace(',', '.')), Integer.parseInt(p[2].trim())));
                        } catch (NumberFormatException x) {
                            throw new IllegalArgumentException("Promedio o faltas no numéricos en: " + linea);
                        }
                    }
                    var r = CalculadorCuadroHonor.calcular(aspirantes, e.dec("minimo"), e.ent("faltas"), e.ent("cupos"));
                    StringBuilder sb = new StringBuilder("Evaluados: " + r.evaluados() + "   Sin méritos: " + r.sinMeritos());
                    if (r.cuadro().isEmpty()) sb.append("\nNadie cumple los requisitos del cuadro de honor.");
                    for (var p : r.cuadro()) sb.append("\n").append(p.puesto()).append(". ").append(p.nombre()).append(" — ").append(p.promedio());
                    return sb.toString();
                }));

        l.add(herramienta("choque-horarios", ACADEMICO, "Choque de horarios", "Detecta si dos bloques de clase del mismo día se solapan.",
                roles(PROFESOR, DIRECTOR, SECRETARIA),
                List.of(hora("inicioA", "Bloque actual: inicio", "08:00"), hora("finA", "Bloque actual: fin", "08:45"),
                        hora("inicioB", "Bloque nuevo: inicio", "08:30"), hora("finB", "Bloque nuevo: fin", "09:15")),
                e -> {
                    var r = ValidadorChoqueHorario.evaluar(e.hora("inicioA"), e.hora("finA"), e.hora("inicioB"), e.hora("finB"));
                    return r.choca() ? "HAY CHOQUE: los bloques coinciden " + r.minutosEnConflicto() + " minuto(s)."
                            : "Sin choque: los bloques no se solapan.";
                }));

        l.add(herramienta("promocion-estudiante", ACADEMICO, "Situación de promoción", "Orienta si el estudiante se promueve, va a recuperación o repite (referencial).",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(ent("total", "Total de asignaturas", "10"), ent("reprobadas", "Asignaturas reprobadas", "1"),
                        num("asistencia", "Asistencia (%)", "92"), num("promedio", "Promedio general (0-100)", "78")),
                e -> {
                    var r = ValidadorPromocionEstudiante.evaluar(e.ent("total"), e.ent("reprobadas"), e.dbl("asistencia"), e.dbl("promedio"));
                    return "Situación: " + switch (r.situacion()) {
                        case PROMOVIDO -> "PROMOVIDO";
                        case RECUPERACION -> "RECUPERACIÓN";
                        case NO_PROMOVIDO -> "NO PROMOVIDO";
                    } + "\n" + r.motivo() + "\nReferencial: la decisión final la toma el reglamento del centro.";
                }));

        l.add(herramienta("conversion-notas", ACADEMICO, "Conversión de notas", "Pasa notas de 0-100 a letra y a la escala de 4.0.",
                roles(ESTUDIANTE, PADRE, PROFESOR, DIRECTOR, SECRETARIA),
                List.of(lista("notas", "Notas (0-100, separadas por coma)", "95, 84, 71, 58")),
                e -> {
                    List<Double> notas = new ArrayList<>();
                    StringBuilder sb = new StringBuilder();
                    for (String n : e.items("notas")) {
                        double v;
                        try { v = Double.parseDouble(n.replace(',', '.')); }
                        catch (NumberFormatException x) { throw new IllegalArgumentException("Nota no válida: " + n); }
                        notas.add(v);
                        sb.append(n).append(" → ").append(EscalaCalificaciones.literal(v)).append(" (").append(ConversorNotas.puntos(v)).append(")\n");
                    }
                    return sb + "Promedio en escala 4.0: " + ConversorNotas.promedioPuntos(notas) + "\nEquivalencia referencial: A 4.0, B 3.0, C 2.0, D 1.0, F 0.0.";
                }));

        // ---------- Bienestar, Administración, Familia y Documentos (10 nuevas herramientas) ----------
        l.add(herramienta("autorizacion-imagen", BIENESTAR, "Autorización de imagen", "Valida consentimientos firmados por padres para uso de imagen escolar.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(texto("codigo", "Código (IMG-AAAA-NNNN)", "IMG-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00010"),
                        op("uso", "Alcance de uso", ValidadorAutorizacionImagen.UsoPermitido.class),
                        fecha("firma", "Fecha de firma", hoy(-30)), fecha("vencimiento", "Fecha de vencimiento", hoy(300)),
                        sn("firmado", "Firmado por tutor", true), fecha("consulta", "Fecha de consulta", hoy(0))),
                e -> {
                    var r = ValidadorAutorizacionImagen.validar(new ValidadorAutorizacionImagen.ConsentimientoImagen(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(ValidadorAutorizacionImagen.UsoPermitido.class, "uso"),
                            e.fecha("firma"), e.fecha("vencimiento"), e.sn("firmado")), e.fecha("consulta"));
                    return "Autorizado: " + si(r.autorizado()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("fondo-caja-chica", ADMINISTRACION, "Fondo de caja chica", "Calcula saldo disponible y alerta de reposición del fondo.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (CAJA-…)", "CAJA-DIR"), num("fondo", "Fondo asignado (RD$)", "10000"),
                        lista("gastos", "Uno por línea: recibo;concepto;monto", "REC-01;Papelería;4500\nREC-02;Agua;3500")),
                e -> {
                    List<CalculadorFondoCajaChica.ComprobanteGasto> gastos = new ArrayList<>();
                    for (String linea : e.lineas("gastos")) {
                        String[] p = linea.split(";");
                        if (p.length != 3) throw new IllegalArgumentException("Formato no válido: " + linea);
                        gastos.add(new CalculadorFondoCajaChica.ComprobanteGasto(
                                p[0].trim(), p[1].trim(), new BigDecimal(p[2].trim().replace(',', '.'))));
                    }
                    var r = CalculadorFondoCajaChica.calcular(e.txt("codigo"), e.dec("fondo"), gastos);
                    return "Gastado: RD$ " + r.totalGastado() + "\nSaldo disponible: RD$ " + r.saldoDisponible()
                            + "\nRequiere reposición: " + si(r.requiereReposicion());
                }));

        l.add(herramienta("donacion-institucional", ADMINISTRACION, "Donación institucional", "Valida donaciones recibidas y acta de recibido conforme.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (DON-AAAA-NNNN)", "DON-2026-0001"), texto("donante", "Donante", "Fundación Lectura"),
                        op("tipo", "Tipo", ValidadorDonacionInstitucional.TipoDonacion.class), num("valor", "Valor estimado (RD$)", "25000"),
                        fecha("fecha", "Fecha de recepción", hoy(-2)), sn("acta", "Acta firmada", true)),
                e -> {
                    var r = ValidadorDonacionInstitucional.validar(new ValidadorDonacionInstitucional.RegistroDonacion(
                            e.txt("codigo"), e.txt("donante"), e.enumerado(ValidadorDonacionInstitucional.TipoDonacion.class, "tipo"),
                            e.dec("valor"), e.fecha("fecha"), e.sn("acta")));
                    return (r.aceptada() ? "Aceptada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("mora-matricula", ADMINISTRACION, "Mora de matrícula anual", "Calcula recargo progresivo por tramos de 15 días vencidos.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(num("saldo", "Saldo base (RD$)", "10000"), ent("dias", "Días vencidos", "30")),
                e -> {
                    var r = CalculadorMoraMatriculaAnual.calcular(e.dec("saldo"), e.ent("dias"));
                    return "Recargo por mora: RD$ " + r.recargoMora() + "\nTotal a pagar: RD$ " + r.totalAPagar();
                }));

        l.add(herramienta("contrato-proveedor", ADMINISTRACION, "Contrato de proveedor", "Verifica vigencia y monto mensual de contratos escolares.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (PROV-AAAA-NNNN)", "PROV-2026-0001"), texto("proveedor", "Proveedor", "Servicios Limpios SRL"),
                        op("servicio", "Servicio", ValidadorContratoProveedorEscolar.ServicioContratado.class),
                        fecha("inicio", "Fecha inicio", hoy(-60)), fecha("fin", "Fecha fin", hoy(300)),
                        num("monto", "Monto mensual (RD$)", "35000"), fecha("referencia", "Fecha de consulta", hoy(0))),
                e -> {
                    var r = ValidadorContratoProveedorEscolar.validar(new ValidadorContratoProveedorEscolar.ContratoProveedor(
                            e.txt("codigo"), e.txt("proveedor"), e.enumerado(ValidadorContratoProveedorEscolar.ServicioContratado.class, "servicio"),
                            e.fecha("inicio"), e.fecha("fin"), e.dec("monto")), e.fecha("referencia"));
                    return "Vigente: " + si(r.vigente()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("voluntariado-familiar", FAMILIA, "Voluntariado familiar", "Valida inscripción de padres/tutores en brigadas escolares.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (VOL-AAAA-NNNN)", "VOL-2026-0001"), texto("tutor", "Nombre del tutor", "Carmen Mejía"),
                        op("brigada", "Brigada", ValidadorVoluntariadoFamiliar.Brigada.class), ent("horas", "Horas al mes (2-40)", "8"),
                        sn("disponibilidad", "Disponibilidad verificada", true)),
                e -> {
                    var r = ValidadorVoluntariadoFamiliar.validar(new ValidadorVoluntariadoFamiliar.InscripcionVoluntario(
                            e.txt("codigo"), e.txt("tutor"), e.enumerado(ValidadorVoluntariadoFamiliar.Brigada.class, "brigada"),
                            e.ent("horas"), e.sn("disponibilidad")));
                    return (r.admitido() ? "Admitido" : "Rechazado") + ": " + r.mensaje();
                }));

        l.add(herramienta("asamblea-padres", FAMILIA, "Asamblea general de padres", "Evalúa quórum (50%) y resultado de mociones familiares.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (ASAM-AAAA-NNNN)", "ASAM-2026-0001"), ent("convocadas", "Familias convocadas", "100"),
                        ent("presentes", "Familias presentes", "60"), ent("favor", "Votos a favor", "45"), ent("contra", "Votos en contra", "10")),
                e -> {
                    var r = GestorAsambleaGeneralPadres.evaluar(new GestorAsambleaGeneralPadres.RegistroAsamblea(
                            e.txt("codigo"), e.ent("convocadas"), e.ent("presentes"), e.ent("favor"), e.ent("contra")));
                    return "Quórum válido: " + si(r.quorumValido()) + "\nMoción aprobada: " + si(r.mocionAprobada()) + "\n" + r.resumen();
                }));

        l.add(herramienta("beca-deportiva-cultural", FAMILIA, "Beca deportiva y cultural", "Evalúa postulaciones por mérito deportivo o artístico.",
                roles(DIRECTOR, PROFESOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (BDC-AAAA-NNNN)", "BDC-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00080"),
                        op("disciplina", "Disciplina", ValidadorBecaDeportivaCultural.Disciplina.class), num("indice", "Índice académico", "84.50"),
                        sn("disciplinaEjemplar", "Conducta ejemplar", true), sn("representa", "Representa al centro", true)),
                e -> {
                    var r = ValidadorBecaDeportivaCultural.validar(new ValidadorBecaDeportivaCultural.PostulacionBeca(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(ValidadorBecaDeportivaCultural.Disciplina.class, "disciplina"),
                            e.dec("indice"), e.sn("disciplinaEjemplar"), e.sn("representa")));
                    return "Elegible: " + si(r.elegible()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("constancia-estudio", DIGITAL, "Constancia de estudio", "Valida el código y genera el detalle de constancia.",
                roles(SECRETARIA, DIRECTOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (CONST-AAAA-NNNNN)", "CONST-2026-00125"), texto("cue", "CUE del estudiante", "SIGE-2026-00045"),
                        texto("grado", "Grado", "4to Secundaria"), texto("periodo", "Período", "2026-2027")),
                e -> ValidadorCodigoConstanciaEstudio.generarDetalle(e.txt("codigo"), e.txt("cue"), e.txt("grado"), e.txt("periodo"))));

        l.add(herramienta("sello-digital-boleta", DIGITAL, "Sello digital de boleta", "Genera y valida sellos institucionales SELLO-XXXX-XXXX.",
                roles(SECRETARIA, DIRECTOR),
                List.of(texto("bloqueA", "Bloque A (4 alfanuméricos)", "AB12"), texto("bloqueB", "Bloque B (4 alfanuméricos)", "CD34")),
                e -> {
                    String sello = ValidadorSelloDigitalBoleta.generarSello(e.txt("bloqueA"), e.txt("bloqueB"));
                    return "Sello generado: " + sello + "\nVálido: " + si(ValidadorSelloDigitalBoleta.esSelloValido(sello));
                }));

        // ---------- 20 nuevas herramientas vinculadas a roles ----------
        l.add(herramienta("homologacion-asignatura", ACADEMICO, "Homologación de asignatura", "Valida convalidaciones por nota mínima y afinidad temática.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (HOM-AAAA-NNNN)", "HOM-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00010"),
                        texto("origen", "Asignatura origen", "Álgebra I"), texto("destino", "Asignatura destino", "Matemática I"),
                        num("nota", "Nota obtenida", "82.00"), ent("afinidad", "Afinidad temática (%)", "85")),
                e -> {
                    var r = ValidadorHomologacionAsignatura.validar(new ValidadorHomologacionAsignatura.SolicitudHomologacion(
                            e.txt("codigo"), e.txt("cue"), e.txt("origen"), e.txt("destino"), e.dec("nota"), e.ent("afinidad")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("ponderacion-trimestral", ACADEMICO, "Ponderación trimestral", "Nota final ponderada (30%, 35%, 35%) y estado académico.",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE, PADRE),
                List.of(num("t1", "Trimestre 1 (30%)", "80"), num("t2", "Trimestre 2 (35%)", "90"), num("t3", "Trimestre 3 (35%)", "86")),
                e -> {
                    var r = CalculadorPonderacionTrimestral.calcular(e.dec("t1"), e.dec("t2"), e.dec("t3"));
                    return "Nota final: " + r.notaFinal() + "\nEstado: " + r.estado();
                }));

        l.add(herramienta("exoneracion-examen", ACADEMICO, "Exoneración de examen final", "Evalúa elegibilidad por excelencia académica y asistencia.",
                roles(PROFESOR, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (EXO-AAAA-NNNN)", "EXO-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00020"),
                        num("promedio", "Promedio parciales", "94.00"), num("asistencia", "Asistencia (%)", "97.00"),
                        ent("faltas", "Faltas graves", "0")),
                e -> {
                    var r = ValidadorExoneracionExamenFinal.evaluar(new ValidadorExoneracionExamenFinal.SolicitudExoneracion(
                            e.txt("codigo"), e.txt("cue"), e.dec("promedio"), e.dec("asistencia"), e.ent("faltas")));
                    return (r.exonerado() ? "Exonerado" : "No exonerado") + ": " + r.mensaje();
                }));

        l.add(herramienta("club-lectura", ACADEMICO, "Club de lectura escolar", "Inscribe estudiantes en el club de lectura y controla el cupo.",
                roles(PROFESOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (CLB-AAAA-NNNN)", "CLB-2026-0001"), texto("libro", "Libro actual", "Cien años de soledad"),
                        texto("cue", "CUE del estudiante", "SIGE-2026-00001")),
                e -> {
                    var club = new GestorClubLecturaEscolar(e.txt("codigo"), e.txt("libro"));
                    boolean ok = club.agregarMiembro(e.txt("cue"));
                    return "Inscrito: " + si(ok) + "\nCupos disponibles: " + club.cuposDisponibles();
                }));

        l.add(herramienta("permiso-ausencia-docente", DOCENTES, "Permiso de ausencia docente", "Valida licencias docentes hasta 5 días con suplente asignado.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (PAD-AAAA-NNNN)", "PAD-2026-0001"), texto("docente", "Código docente", "DOC-10"),
                        op("tipo", "Tipo", ValidadorPermisoAusenciaDocente.TipoPermiso.class), ent("dias", "Días (1-5)", "2"),
                        texto("suplente", "Docente suplente", "DOC-15"), sn("justificativo", "Adjunta justificativo", true)),
                e -> {
                    var r = ValidadorPermisoAusenciaDocente.validar(new ValidadorPermisoAusenciaDocente.SolicitudPermisoDocente(
                            e.txt("codigo"), e.txt("docente"), e.enumerado(ValidadorPermisoAusenciaDocente.TipoPermiso.class, "tipo"),
                            e.ent("dias"), e.txt("suplente"), e.sn("justificativo")));
                    return (r.aprobado() ? "Aprobado" : "Rechazado") + ": " + r.mensaje();
                }));

        l.add(herramienta("evaluacion-pares-docente", DOCENTES, "Evaluación entre pares", "Promedio formativo de acompañamiento docente (escala 1-5).",
                roles(DIRECTOR, PROFESOR),
                List.of(ent("c1", "Planificación (1-5)", "5"), ent("c2", "Didáctica (1-5)", "4"),
                        ent("c3", "Clima de aula (1-5)", "5"), ent("c4", "Evaluación (1-5)", "4")),
                e -> {
                    var r = CalculadorEvaluacionParesDocente.calcular(e.ent("c1"), e.ent("c2"), e.ent("c3"), e.ent("c4"));
                    return "Promedio: " + r.promedio() + " / 5.00\nNivel: " + r.nivel();
                }));

        l.add(herramienta("publicacion-academica-docente", DOCENTES, "Publicación académica docente", "Valida guías didácticas y artículos revisados por coordinación.",
                roles(DIRECTOR, PROFESOR),
                List.of(texto("codigo", "Código (PUBD-AAAA-NNNN)", "PUBD-2026-0001"), texto("docente", "Código docente", "DOC-05"),
                        texto("titulo", "Título (mín. 8 caracteres)", "Guía de laboratorio de física"),
                        op("tipo", "Tipo de material", ValidadorPublicacionAcademicaDocente.TipoMaterial.class),
                        ent("paginas", "Páginas", "12"), sn("revisado", "Revisado por coordinación", true)),
                e -> {
                    var r = ValidadorPublicacionAcademicaDocente.validar(new ValidadorPublicacionAcademicaDocente.PublicacionDocente(
                            e.txt("codigo"), e.txt("docente"), e.txt("titulo"),
                            e.enumerado(ValidadorPublicacionAcademicaDocente.TipoMaterial.class, "tipo"),
                            e.ent("paginas"), e.sn("revisado")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("botiquin-aula", BIENESTAR, "Inspección de botiquín", "Verifica insumos básicos y vigencia de botiquines en aulas.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (BOT-AAAA-NNNN)", "BOT-2026-0001"), texto("ubicacion", "Ubicación", "Aula 102"),
                        fecha("revision", "Fecha revisión", hoy(0)), fecha("vencimiento", "Próximo vencimiento", hoy(180)),
                        sn("gasas", "Gasas y alcohol", true), sn("vendas", "Vendas y guantes", true),
                        fecha("referencia", "Fecha consulta", hoy(0))),
                e -> {
                    var r = ValidadorBotiquinAula.evaluar(new ValidadorBotiquinAula.InspeccionBotiquin(
                            e.txt("codigo"), e.txt("ubicacion"), e.fecha("revision"), e.fecha("vencimiento"),
                            e.sn("gasas"), e.sn("vendas")), e.fecha("referencia"));
                    return "Apto: " + si(r.apto()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("alergia-medicamento", BIENESTAR, "Alerta de alergia médica", "Registra alertas a medicamentos con contacto de emergencia.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(texto("codigo", "Código (MED-AAAA-NNNN)", "MED-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00030"),
                        texto("principio", "Principio activo", "Penicilina"),
                        op("gravedad", "Gravedad", ValidadorAlergiaMedicamento.GravedadReaccion.class),
                        texto("telefono", "Teléfono emergencia", "809-555-1234"), sn("tutor", "Validado por tutor", true)),
                e -> {
                    var r = ValidadorAlergiaMedicamento.validar(new ValidadorAlergiaMedicamento.FichaAlergia(
                            e.txt("codigo"), e.txt("cue"), e.txt("principio"),
                            e.enumerado(ValidadorAlergiaMedicamento.GravedadReaccion.class, "gravedad"),
                            e.txt("telefono"), e.sn("tutor")));
                    return "Registrada: " + si(r.registrada()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("transporte-seguro", BIENESTAR, "Checklist de transporte seguro", "Verifica seguridad vial de autobuses antes de iniciar ruta.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (TRN-AAAA-NNNN)", "TRN-2026-0001"), texto("ruta", "Ruta", "RUTA-04"),
                        sn("cinturones", "Cinturones funcionales", true), sn("extintor", "Extintor vigente", true),
                        sn("botiquin", "Botiquín a bordo", true), sn("licencia", "Licencia vigente", true)),
                e -> {
                    var r = GestorProtocoloTransporteSeguro.verificar(new GestorProtocoloTransporteSeguro.ChecklistUnidad(
                            e.txt("codigo"), e.txt("ruta"), e.sn("cinturones"), e.sn("extintor"), e.sn("botiquin"), e.sn("licencia")));
                    return "Habilitada: " + si(r.habilitada()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("dieta-especial-comedor", BIENESTAR, "Dieta especial de comedor", "Autoriza dietas médicas especiales en el comedor escolar.",
                roles(SECRETARIA, DIRECTOR, PADRE),
                List.of(texto("codigo", "Código (DIE-AAAA-NNNN)", "DIE-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00040"),
                        op("dieta", "Tipo de dieta", ValidadorDietaEspecialComedor.TipoDieta.class),
                        sn("certificado", "Certificado médico adjunto", true), sn("direccion", "Autorizado por dirección", true)),
                e -> {
                    var r = ValidadorDietaEspecialComedor.validar(new ValidadorDietaEspecialComedor.SolicitudDieta(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(ValidadorDietaEspecialComedor.TipoDieta.class, "dieta"),
                            e.sn("certificado"), e.sn("direccion")));
                    return (r.aprobada() ? "Autorizada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("depreciacion-equipo", ADMINISTRACION, "Depreciación de equipo escolar", "Calcula depreciación lineal anual y valor en libros.",
                roles(DIRECTOR, SECRETARIA),
                List.of(num("costo", "Costo inicial (RD$)", "50000"), num("residual", "Valor residual (RD$)", "5000"),
                        ent("vida", "Vida útil (años)", "5"), ent("uso", "Años de uso", "2")),
                e -> {
                    var r = CalculadorDepreciacionEquipoEscolar.calcular(e.dec("costo"), e.dec("residual"), e.ent("vida"), e.ent("uso"));
                    return "Depreciación anual: RD$ " + r.depreciacionAnual() + "\nAcumulada: RD$ " + r.depreciacionAcumulada()
                            + "\nValor en libros: RD$ " + r.valorActualEnLibros();
                }));

        l.add(herramienta("orden-compra-escolar", ADMINISTRACION, "Orden de compra escolar", "Valida órdenes de compra y cotizaciones comparativas.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (OC-AAAA-NNNN)", "OC-2026-0001"), texto("proveedor", "Proveedor", "Suplidora Escolar"),
                        texto("concepto", "Concepto", "Proyectores"), num("monto", "Monto total (RD$)", "22000"),
                        ent("cotizaciones", "Cotizaciones adjuntas", "2")),
                e -> {
                    var r = ValidadorOrdenCompraEscolar.validar(new ValidadorOrdenCompraEscolar.OrdenCompra(
                            e.txt("codigo"), e.txt("proveedor"), e.txt("concepto"), e.dec("monto"), e.ent("cotizaciones")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("viatico-excursion-docente", ADMINISTRACION, "Viáticos de excursión docente", "Calcula viáticos diarios para docentes acompañantes.",
                roles(DIRECTOR, SECRETARIA),
                List.of(ent("docentes", "Cantidad de docentes", "3"), ent("dias", "Días de excursión", "2"),
                        num("tarifa", "Tarifa diaria (RD$)", "1200"), sn("coordinador", "Incluye bono coordinador", true)),
                e -> {
                    var r = CalculadorViaticoExcursionDocente.calcular(e.ent("docentes"), e.ent("dias"), e.dec("tarifa"), e.sn("coordinador"));
                    return "Docentes: " + r.docentes() + "   Días: " + r.dias() + "\nTotal asignado: RD$ " + r.totalAsignado();
                }));

        l.add(herramienta("reserva-salon-actos", ADMINISTRACION, "Reserva de salón de actos", "Valida reservas del salón principal por aforo y responsable.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (SALON-AAAA-NNNN)", "SALON-2026-0001"), texto("evento", "Evento", "Graduación"),
                        texto("responsable", "Responsable", "Dirección"), fecha("fecha", "Fecha", hoy(10)),
                        ent("asistentes", "Asistentes (10-300)", "250")),
                e -> {
                    var r = ValidadorReservaSalonActos.validar(new ValidadorReservaSalonActos.SolicitudSalon(
                            e.txt("codigo"), e.txt("evento"), e.txt("responsable"), e.fecha("fecha"), e.ent("asistentes")));
                    return (r.aprobada() ? "Aprobada" : "Rechazada") + ": " + r.mensaje();
                }));

        l.add(herramienta("buzon-sugerencias-familiar", FAMILIA, "Buzón de sugerencias", "Registra sugerencias de padres y tutores para seguimiento.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (SUG-AAAA-NNNN)", "SUG-2026-0001"),
                        op("categoria", "Categoría", ValidadorBuzonSugerenciasFamiliar.Categoria.class),
                        texto("detalle", "Detalle (mín. 15 caracteres)", "Ampliar horario de biblioteca los viernes por la tarde."),
                        sn("seguimiento", "Acepta seguimiento", true)),
                e -> {
                    var r = ValidadorBuzonSugerenciasFamiliar.validar(new ValidadorBuzonSugerenciasFamiliar.Sugerencia(
                            e.txt("codigo"), e.enumerado(ValidadorBuzonSugerenciasFamiliar.Categoria.class, "categoria"),
                            e.txt("detalle"), e.sn("seguimiento")));
                    return "Recibida: " + si(r.recibida()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("escuela-verano-familiar", FAMILIA, "Escuela de verano familiar", "Inscribe familias y estudiantes en talleres de verano.",
                roles(DIRECTOR, SECRETARIA, PADRE, ESTUDIANTE),
                List.of(texto("codigo", "Código (VER-AAAA-NNNN)", "VER-2026-0001"), texto("cue", "CUE del estudiante", "SIGE-2026-00055"),
                        op("taller", "Taller", GestorEscuelaVeranoFamiliar.Taller.class), ent("integrantes", "Integrantes (1-6)", "3"),
                        sn("compromiso", "Compromiso de asistencia", true)),
                e -> {
                    var r = GestorEscuelaVeranoFamiliar.validar(new GestorEscuelaVeranoFamiliar.InscripcionVerano(
                            e.txt("codigo"), e.txt("cue"), e.enumerado(GestorEscuelaVeranoFamiliar.Taller.class, "taller"),
                            e.ent("integrantes"), e.sn("compromiso")));
                    return "Confirmada: " + si(r.confirmada()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("reconocimiento-familiar", FAMILIA, "Reconocimiento familiar", "Evalúa nominaciones de familias destacadas del ciclo.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (REC-AAAA-NNNN)", "REC-2026-0001"), texto("familia", "Nombre de familia", "Familia Pérez"),
                        ent("actividades", "Actividades apoyadas", "4"), sn("sinIncidencias", "Sin incidencias pendientes", true)),
                e -> {
                    var r = ValidadorReconocimientoFamiliar.evaluar(new ValidadorReconocimientoFamiliar.Nominacion(
                            e.txt("codigo"), e.txt("familia"), e.ent("actividades"), e.sn("sinIncidencias")));
                    return "Elegible: " + si(r.elegible()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("codigo-expediente-digital", DIGITAL, "Código de expediente digital", "Valida y normaliza códigos EXP-AAAA-NNNNN del SIGE.",
                roles(SECRETARIA, DIRECTOR),
                List.of(texto("codigo", "Código (EXP-AAAA-NNNNN)", "EXP-2026-00012")),
                e -> "Código normalizado: " + ValidadorCodigoExpedienteDigital.normalizar(e.txt("codigo"))));

        l.add(herramienta("codigo-diploma-graduacion", DIGITAL, "Código de diploma de graduación", "Valida códigos DIP-AAAA-NNNNN y genera referencia.",
                roles(SECRETARIA, DIRECTOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (DIP-AAAA-NNNNN)", "DIP-2026-00321"), texto("cue", "CUE del graduando", "SIGE-2026-00010"),
                        texto("promocion", "Promoción", "2026")),
                e -> ValidadorCodigoDiplomaGraduacion.emitirReferencia(e.txt("codigo"), e.txt("cue"), e.txt("promocion"))));

        // ---------- 10 nuevas herramientas vinculadas a roles (total 106) ----------
        l.add(herramienta("recurso-didactico", ACADEMICO, "Recurso didáctico digital", "Valida formato, tamaño y licencia de recursos educativos.",
                roles(DIRECTOR, PROFESOR, ESTUDIANTE),
                List.of(texto("codigo", "Código (DID-AAAA-NNNN)", "DID-2026-0001"), texto("titulo", "Título", "Guía de ecuaciones cuadráticas"),
                        op("formato", "Formato", ValidadorRecursoDidactico.Formato.class), ent("tamano", "Tamaño (MB, 1-50)", "12"),
                        sn("licencia", "Libre de derechos / con licencia", true)),
                e -> {
                    var r = ValidadorRecursoDidactico.validar(new ValidadorRecursoDidactico.RecursoDigital(
                            e.txt("codigo"), e.txt("titulo"), e.enumerado(ValidadorRecursoDidactico.Formato.class, "formato"),
                            e.ent("tamano"), e.sn("licencia")));
                    return "Válido: " + si(r.valido()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("promedio-ponderado-creditos", ACADEMICO, "Promedio ponderado por créditos", "Calcula el promedio ponderado por créditos y clasifica rendimiento.",
                roles(DIRECTOR, SECRETARIA, PROFESOR, ESTUDIANTE, PADRE),
                List.of(lista("materias", "Una por línea: nota;créditos", "95;4\n85;2\n88;3")),
                e -> {
                    List<CalculadorPromedioPonderadoCreditos.MateriaConCredito> mats = new ArrayList<>();
                    for (String linea : e.lineas("materias")) {
                        String[] p = linea.split(";");
                        if (p.length != 2) throw new IllegalArgumentException("Formato no válido: " + linea);
                        mats.add(new CalculadorPromedioPonderadoCreditos.MateriaConCredito(
                                new BigDecimal(p[0].trim().replace(',', '.')), Integer.parseInt(p[1].trim())));
                    }
                    var r = CalculadorPromedioPonderadoCreditos.calcular(mats);
                    return "Total créditos: " + r.totalCreditos() + "\nPromedio ponderado: " + r.promedioPonderado()
                            + "\nNivel: " + r.nivel();
                }));

        l.add(herramienta("tutoria-individual-docente", ACADEMICO, "Tutoría individual docente", "Confirma sesiones agendadas de acompañamiento individual.",
                roles(DIRECTOR, PROFESOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (TIND-AAAA-NNNN)", "TIND-2026-0001"), texto("docente", "Código docente", "DOC-12"),
                        texto("cue", "CUE del estudiante", "SIGE-2026-00015"), fecha("fecha", "Fecha", hoy(2)),
                        ent("duracion", "Duración (min, 15-60)", "45"), texto("tema", "Tema", "Refuerzo de álgebra")),
                e -> {
                    var r = ValidadorTutoriaIndividualDocente.validar(new ValidadorTutoriaIndividualDocente.SesionTutoria(
                            e.txt("codigo"), e.txt("docente"), e.txt("cue"), e.fecha("fecha"), e.ent("duracion"), e.txt("tema")));
                    return "Confirmada: " + si(r.confirmada()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("antiguedad-docente", DOCENTES, "Antigüedad docente", "Calcula años de servicio y bonificación institucional por antigüedad.",
                roles(DIRECTOR, SECRETARIA),
                List.of(ent("ingreso", "Año de ingreso", "2016"), ent("referencia", "Año de referencia", "2026"),
                        num("salario", "Salario base (RD$)", "40000")),
                e -> {
                    var r = CalculadorAntiguedadDocente.calcular(e.ent("ingreso"), e.ent("referencia"), e.dec("salario"));
                    return "Años de servicio: " + r.aniosServicio() + "\nBonificación: " + r.porcentajeBonificacion()
                            + " %\nMonto: RD$ " + r.montoBonificacion();
                }));

        l.add(herramienta("simulacro-evacuacion-aula", BIENESTAR, "Evacuación por aula", "Valida bitácoras de evacuación y conteo de alumnos en simulacros.",
                roles(DIRECTOR, SECRETARIA, PROFESOR),
                List.of(texto("codigo", "Código (EVAC-AAAA-NNNN)", "EVAC-2026-0001"), texto("aula", "Aula", "Aula 201"),
                        texto("punto", "Punto de encuentro", "Patio Norte"), ent("presentes", "Estudiantes presentes", "28"),
                        ent("evacuados", "Estudiantes evacuados", "28"), texto("responsable", "Responsable", "Prof. Morales")),
                e -> {
                    var r = ValidadorSimulacroEvacuacionAula.validar(new ValidadorSimulacroEvacuacionAula.BitacoraAula(
                            e.txt("codigo"), e.txt("aula"), e.txt("punto"), e.ent("presentes"), e.ent("evacuados"), e.txt("responsable")));
                    return "Conforme: " + si(r.conforme()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("temperatura-comedor", BIENESTAR, "Control térmico de comedor", "Verifica rangos seguros de temperatura en alimentos.",
                roles(SECRETARIA, DIRECTOR),
                List.of(texto("codigo", "Código (TEMP-AAAA-NNNN)", "TEMP-2026-0001"),
                        op("tipo", "Tipo de alimento", ValidadorControlTemperaturaComedor.TipoAlimento.class),
                        num("temp", "Temperatura (°C)", "3.0"), texto("lote", "Lote", "LOTE-A")),
                e -> {
                    var r = ValidadorControlTemperaturaComedor.verificar(new ValidadorControlTemperaturaComedor.MedicionTemperatura(
                            e.txt("codigo"), e.enumerado(ValidadorControlTemperaturaComedor.TipoAlimento.class, "tipo"),
                            e.dec("temp"), e.txt("lote")));
                    return "Segura: " + si(r.segura()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("costo-excursion-alumno", ADMINISTRACION, "Costo de excursión por alumno", "Prorratea transporte, entradas y refrigerios por estudiante.",
                roles(SECRETARIA, DIRECTOR, PROFESOR, PADRE),
                List.of(ent("alumnos", "Cantidad de alumnos", "25"), num("transporte", "Transporte fijo (RD$)", "5000"),
                        num("entradas", "Entradas por alumno (RD$)", "200"), num("refrigerio", "Refrigerio por alumno (RD$)", "150")),
                e -> {
                    var r = CalculadorCostoExcursionPorAlumno.calcular(
                            e.ent("alumnos"), e.dec("transporte"), e.dec("entradas"), e.dec("refrigerio"));
                    return "Costo total: RD$ " + r.costoTotalExcursion() + "\nPor alumno: RD$ " + r.costoPorAlumno();
                }));

        l.add(herramienta("baja-mobiliario", ADMINISTRACION, "Baja de mobiliario", "Valida actas de descargo de mobiliario o equipos obsoletos.",
                roles(DIRECTOR, SECRETARIA),
                List.of(texto("codigo", "Código (BAJA-AAAA-NNNN)", "BAJA-2026-0001"), texto("articulo", "Código artículo (INV-…)", "INV-001"),
                        op("motivo", "Motivo", ValidadorBajaMobiliarioEscolar.MotivoBaja.class),
                        texto("dictamen", "Dictamen técnico (mín. 10 car.)", "Estructura metálica fracturada sin reparación"),
                        sn("aprobado", "Aprobado por dirección", true)),
                e -> {
                    var r = ValidadorBajaMobiliarioEscolar.validar(new ValidadorBajaMobiliarioEscolar.ActaBaja(
                            e.txt("codigo"), e.txt("articulo"), e.enumerado(ValidadorBajaMobiliarioEscolar.MotivoBaja.class, "motivo"),
                            e.txt("dictamen"), e.sn("aprobado")));
                    return "Procedente: " + si(r.procedente()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("comite-padres-curso", FAMILIA, "Comité de padres por curso", "Valida la conformación reglamentaria de directivas de curso.",
                roles(DIRECTOR, SECRETARIA, PADRE),
                List.of(texto("codigo", "Código (CPC-AAAA-NNNN)", "CPC-2026-0001"), texto("curso", "Curso", "5to Primaria"),
                        texto("presidente", "Presidente", "Ana Ruiz"), texto("secretario", "Secretario", "Luis Soto"),
                        texto("tesorero", "Tesorero", "Marta Díaz")),
                e -> {
                    var r = ValidadorComitePadresCurso.validar(new ValidadorComitePadresCurso.DirectivaComite(
                            e.txt("codigo"), e.txt("curso"), e.txt("presidente"), e.txt("secretario"), e.txt("tesorero")));
                    return "Válido: " + si(r.valido()) + "\n" + r.mensaje();
                }));

        l.add(herramienta("solicitud-transcript", DIGITAL, "Solicitud de transcript", "Valida códigos TRNS-AAAA-NNNNN y genera resumen oficial.",
                roles(SECRETARIA, DIRECTOR, ESTUDIANTE, PADRE),
                List.of(texto("codigo", "Código (TRNS-AAAA-NNNNN)", "TRNS-2026-00099"), texto("cue", "CUE del estudiante", "SIGE-2026-00010"),
                        texto("destino", "Institución destino", "UNEV"), sn("sellado", "Incluye sello institucional", true)),
                e -> ValidadorCodigoSolicitudTranscript.generarResumen(e.txt("codigo"), e.txt("cue"), e.txt("destino"), e.sn("sellado"))));

        l.addAll(CatalogoMejorasRol.todas());

        return List.copyOf(l);
    }
}
