package com.unev.sige.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reglas de las mejoras por rol (5 por cada rol: profesor, estudiante, padre, director y secretaría).
 * Son funciones puras: reciben datos ya leídos del formulario y devuelven el texto del resultado.
 * Los umbrales marcados como referenciales son orientativos y no sustituyen el reglamento del centro.
 */
public final class ReglasPorRol {

    private ReglasPorRol() { }

    // ------------------------------------------------------------------ utilidades

    static double redondear(double v) { return Math.round(v * 100.0) / 100.0; }

    static void positivo(double v, String nombre) {
        if (!(v > 0)) throw new IllegalArgumentException(nombre + " debe ser mayor que cero.");
    }

    static void nota(double v, String contexto) {
        if (v < 0 || v > 100) throw new IllegalArgumentException("La nota " + contexto + " debe estar entre 0 y 100.");
    }

    static double numero(String s, String contexto) {
        try {
            double d = Double.parseDouble(s.trim().replace(',', '.'));
            if (Double.isNaN(d) || Double.isInfinite(d)) throw new NumberFormatException();
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número no válido en " + contexto + ": " + s.trim());
        }
    }

    static String[] partes(String linea, int esperadas) {
        String[] p = linea.split(";");
        if (p.length != esperadas) throw new IllegalArgumentException("Formato de línea no válido: " + linea);
        for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
        return p;
    }

    static List<Double> notas(List<String> textos) {
        if (textos.isEmpty()) throw new IllegalArgumentException("Escribe al menos una nota.");
        List<Double> r = new ArrayList<>();
        for (String t : textos) {
            double v = numero(t, "las notas");
            nota(v, t);
            r.add(v);
        }
        return r;
    }

    static String sinTildes(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    static LocalDate fecha(String s, String contexto) {
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida en " + contexto + " (AAAA-MM-DD): " + s.trim());
        }
    }

    static String dinero(BigDecimal v) { return "RD$ " + String.format(Locale.US, "%,.2f", v); }

    static double promedio(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).average().orElse(0); }

    // ------------------------------------------------------------------ PROFESOR

    public static final class Profesor {
        private Profesor() { }

        /** Horas de corrección que faltan y si caben en el tiempo disponible. */
        public static String ritmoCorreccion(int trabajos, double minutosPorTrabajo, int dias, double horasPorDia) {
            if (trabajos <= 0 || dias <= 0) throw new IllegalArgumentException("Los trabajos y los días deben ser mayores que cero.");
            positivo(minutosPorTrabajo, "El tiempo por trabajo");
            positivo(horasPorDia, "Las horas diarias");
            double total = trabajos * minutosPorTrabajo / 60.0;
            double porDia = total / dias;
            boolean cabe = porDia <= horasPorDia;
            return "Tiempo total de corrección: " + redondear(total) + " h.\nNecesita " + redondear(porDia) + " h por día durante " + dias + " días.\n"
                    + (cabe ? "Cabe en su disponibilidad de " + horasPorDia + " h diarias."
                            : "No cabe: le faltan " + redondear(total - horasPorDia * dias) + " h. Pida más plazo o reparta la corrección.");
        }

        /** Resumen estadístico y distribución por letra de las notas de un grupo. */
        public static String distribucion(List<String> textos) {
            List<Double> n = notas(textos);
            List<Double> orden = new ArrayList<>(n);
            orden.sort(null);
            int m = orden.size();
            double mediana = m % 2 == 1 ? orden.get(m / 2) : (orden.get(m / 2 - 1) + orden.get(m / 2)) / 2.0;
            long aprobados = n.stream().filter(EscalaCalificaciones::aprueba).count();
            Map<String, Integer> letras = new TreeMap<>();
            for (double v : n) letras.merge(EscalaCalificaciones.literal(v), 1, Integer::sum);
            StringBuilder sb = new StringBuilder();
            sb.append("Estudiantes: ").append(m).append("\nPromedio: ").append(redondear(promedio(n))).append("\nMediana: ").append(redondear(mediana))
                    .append("\nMás alta: ").append(orden.get(m - 1)).append(" · Más baja: ").append(orden.get(0))
                    .append("\nAprobados: ").append(aprobados).append(" de ").append(m).append(" (").append(redondear(aprobados * 100.0 / m)).append(" %)\nPor letra:");
            letras.forEach((k, v) -> sb.append(" ").append(k).append("=").append(v));
            return sb.toString();
        }

        /** Efecto de sumar puntos a todas las notas (con tope de 100). */
        public static String ajusteDeNotas(List<String> textos, double puntos) {
            List<Double> n = notas(textos);
            if (puntos < 0 || puntos > 30) throw new IllegalArgumentException("Los puntos a sumar deben estar entre 0 y 30.");
            List<Double> nuevas = n.stream().map(v -> Math.min(100.0, v + puntos)).toList();
            long antes = n.stream().filter(EscalaCalificaciones::aprueba).count();
            long despues = nuevas.stream().filter(EscalaCalificaciones::aprueba).count();
            return "Promedio antes: " + redondear(promedio(n)) + " → después: " + redondear(promedio(nuevas))
                    + "\nAprobados antes: " + antes + " → después: " + despues + " (de " + n.size() + ")"
                    + "\nNingún resultado pasa de 100. Un ajuste general debe estar permitido por el reglamento del centro.";
        }

        /** Reparte los minutos de una clase entre sus momentos; los porcentajes deben sumar 100. */
        public static String repartoDeClase(int minutos, double inicio, double desarrollo, double practica, double cierre) {
            if (minutos < 10 || minutos > 240) throw new IllegalArgumentException("La duración debe estar entre 10 y 240 minutos.");
            double suma = inicio + desarrollo + practica + cierre;
            if (inicio < 0 || desarrollo < 0 || practica < 0 || cierre < 0 || Math.abs(suma - 100.0) > 0.01)
                throw new IllegalArgumentException("Los porcentajes deben ser positivos y sumar 100 (suman " + redondear(suma) + ").");
            return "Inicio: " + redondear(minutos * inicio / 100) + " min\nDesarrollo: " + redondear(minutos * desarrollo / 100)
                    + " min\nPráctica: " + redondear(minutos * practica / 100) + " min\nCierre: " + redondear(minutos * cierre / 100) + " min\nTotal: " + minutos + " min";
        }

        /** Nota final ponderada de actividades «nombre;nota;peso». Los pesos deben sumar 100. */
        public static String notaPonderada(List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos una actividad.");
            double pesos = 0, puntos = 0;
            StringBuilder sb = new StringBuilder();
            for (String linea : lineas) {
                String[] p = partes(linea, 3);
                double nota = numero(p[1], linea), peso = numero(p[2], linea);
                nota(nota, "de «" + p[0] + "»");
                if (peso <= 0) throw new IllegalArgumentException("El peso de «" + p[0] + "» debe ser mayor que cero.");
                pesos += peso;
                puntos += nota * peso / 100.0;
                sb.append(p[0]).append(": ").append(nota).append(" × ").append(peso).append(" % = ").append(redondear(nota * peso / 100.0)).append("\n");
            }
            if (Math.abs(pesos - 100.0) > 0.01) throw new IllegalArgumentException("Los pesos deben sumar 100 % (suman " + redondear(pesos) + ").");
            return sb + "Nota final: " + redondear(puntos) + (EscalaCalificaciones.aprueba(puntos) ? " (aprobado)" : " (no alcanza la nota mínima de " + EscalaCalificaciones.NOTA_MINIMA_APROBAR + ")");
        }
    }

    // ------------------------------------------------------------------ ESTUDIANTE

    public static final class Estudiante {
        private Estudiante() { }

        /** Reparte las horas de estudio de la semana en proporción a la dificultad (1 a 5) de cada asignatura. */
        public static String planDeEstudio(List<String> lineas, double horasSemana) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos una asignatura.");
            positivo(horasSemana, "Las horas semanales");
            double total = 0;
            List<String[]> items = new ArrayList<>();
            for (String linea : lineas) {
                String[] p = partes(linea, 2);
                double d = numero(p[1], linea);
                if (d < 1 || d > 5) throw new IllegalArgumentException("La dificultad de «" + p[0] + "» debe estar entre 1 y 5.");
                total += d;
                items.add(new String[] {p[0], p[1]});
            }
            StringBuilder sb = new StringBuilder();
            for (String[] it : items) {
                sb.append(it[0]).append(": ").append(redondear(horasSemana * numero(it[1], it[0]) / total)).append(" h por semana\n");
            }
            return sb + "Total: " + horasSemana + " h. Más horas para lo más difícil; ajusta con lo que veas en tus notas.";
        }

        /** Días que faltan para cada examen, del más cercano al más lejano. */
        public static String cuentaRegresiva(LocalDate hoy, List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos un examen.");
            record Examen(String nombre, long dias) { }
            List<Examen> l = new ArrayList<>();
            for (String linea : lineas) {
                String[] p = partes(linea, 2);
                l.add(new Examen(p[0], ChronoUnit.DAYS.between(hoy, fecha(p[1], linea))));
            }
            l.sort((a, b) -> Long.compare(a.dias(), b.dias()));
            StringBuilder sb = new StringBuilder();
            for (Examen e : l) {
                sb.append(e.nombre()).append(": ").append(e.dias() < 0 ? "ya pasó (hace " + (-e.dias()) + " días)"
                        : e.dias() == 0 ? "es hoy" : "faltan " + e.dias() + (e.dias() == 1 ? " día" : " días")).append("\n");
            }
            return sb.toString().trim();
        }

        /** Faltas que todavía puede tener sin bajar de la asistencia mínima. */
        public static String faltasPermitidas(int clasesTotales, int faltas) {
            if (clasesTotales <= 0) throw new IllegalArgumentException("Las clases totales deben ser mayores que cero.");
            if (faltas < 0 || faltas > clasesTotales) throw new IllegalArgumentException("Las faltas deben estar entre 0 y las clases totales.");
            int maximo = (int) Math.floor(clasesTotales * (100.0 - ValidadorPromocionEstudiante.ASISTENCIA_MINIMA) / 100.0);
            int quedan = maximo - faltas;
            double asistencia = (clasesTotales - faltas) * 100.0 / clasesTotales;
            return "Máximo de faltas para mantener el " + ValidadorPromocionEstudiante.ASISTENCIA_MINIMA + " % de asistencia: " + maximo
                    + "\nAsistencia si el período terminara hoy: " + redondear(asistencia) + " %\n"
                    + (quedan >= 0 ? "Todavía puedes faltar " + quedan + (quedan == 1 ? " vez." : " veces.")
                            : "Ya superaste el máximo por " + (-quedan) + ". Habla con tu profesor o con secretaría.");
        }

        /** Promedio que se necesita en las asignaturas que faltan para alcanzar una meta general. */
        public static String metaDePromedio(double actual, int cursadas, int restantes, double meta) {
            nota(actual, "actual");
            nota(meta, "meta");
            if (cursadas <= 0 || restantes <= 0) throw new IllegalArgumentException("Las asignaturas cursadas y restantes deben ser mayores que cero.");
            double necesario = redondear((meta * (cursadas + restantes) - actual * cursadas) / restantes);
            if (necesario <= 0) return "Ya aseguraste la meta de " + meta + " aunque saques 0 en lo que falta.";
            if (necesario > 100) return "Con " + restantes + " asignaturas restantes no alcanzas " + meta + " (haría falta " + necesario
                    + "). Puedes llegar como máximo a " + redondear((actual * cursadas + 100.0 * restantes) / (cursadas + restantes)) + ".";
            return "Necesitas un promedio de " + necesario + " en las " + restantes + " asignaturas que faltan para llegar a " + meta + ".";
        }

        /** Sesiones de estudio con pausas (técnica Pomodoro) para un tiempo total. */
        public static String sesionesDeEstudio(int minutosTotales, LocalTime inicio, int foco, int pausaCorta, int pausaLarga) {
            if (minutosTotales < 10 || minutosTotales > 600) throw new IllegalArgumentException("El tiempo total debe estar entre 10 y 600 minutos.");
            if (foco < 10 || foco > 90) throw new IllegalArgumentException("El bloque de estudio debe durar entre 10 y 90 minutos.");
            if (pausaCorta < 1 || pausaLarga < pausaCorta || pausaLarga > 60) throw new IllegalArgumentException("Las pausas no son válidas (la larga no puede ser menor que la corta).");
            int restante = minutosTotales, sesiones = 0, pausas = 0, reloj = 0;
            StringBuilder sb = new StringBuilder();
            while (restante > 0) {
                int bloque = Math.min(foco, restante);
                sesiones++;
                sb.append("Sesión ").append(sesiones).append(": ").append(inicio.plusMinutes(reloj)).append(" - ").append(inicio.plusMinutes(reloj + bloque)).append("\n");
                reloj += bloque;
                restante -= bloque;
                if (restante > 0) {
                    int p = sesiones % 4 == 0 ? pausaLarga : pausaCorta;
                    reloj += p;
                    pausas += p;
                }
            }
            return sb + "Sesiones: " + sesiones + " · Pausas: " + pausas + " min · Termina a las " + inicio.plusMinutes(reloj);
        }
    }

    // ------------------------------------------------------------------ PADRE / TUTOR

    public static final class Padre {
        private Padre() { }

        /** Gasto escolar anual y mensual a partir de «concepto;monto;pagos al año». */
        public static String presupuestoFamiliar(List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos un gasto.");
            BigDecimal anual = BigDecimal.ZERO;
            String mayor = "";
            BigDecimal mayorMonto = BigDecimal.ZERO;
            StringBuilder sb = new StringBuilder();
            for (String linea : lineas) {
                String[] p = partes(linea, 3);
                BigDecimal monto = BigDecimal.valueOf(numero(p[1], linea));
                int veces = (int) numero(p[2], linea);
                if (monto.signum() < 0 || veces < 1 || veces > 12) throw new IllegalArgumentException("Monto o pagos al año no válidos en: " + linea);
                BigDecimal subtotal = monto.multiply(BigDecimal.valueOf(veces));
                anual = anual.add(subtotal);
                if (subtotal.compareTo(mayorMonto) > 0) { mayorMonto = subtotal; mayor = p[0]; }
                sb.append(p[0]).append(": ").append(dinero(subtotal)).append(" al año\n");
            }
            return sb + "Total anual: " + dinero(anual) + "\nPromedio mensual: " + dinero(anual.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP))
                    + (mayor.isEmpty() ? "" : "\nEl gasto más grande es «" + mayor + "» (" + dinero(mayorMonto) + ").");
        }

        /** Calendario de cuotas mensuales; la última absorbe la diferencia de redondeo. */
        public static String calendarioDeCuotas(BigDecimal total, int cuotas, LocalDate primera) {
            if (total.signum() <= 0) throw new IllegalArgumentException("El total debe ser mayor que cero.");
            if (cuotas < 1 || cuotas > 24) throw new IllegalArgumentException("Las cuotas deben estar entre 1 y 24.");
            BigDecimal cuota = total.divide(BigDecimal.valueOf(cuotas), 2, RoundingMode.DOWN);
            BigDecimal ultima = total.subtract(cuota.multiply(BigDecimal.valueOf(cuotas - 1)));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < cuotas; i++) {
                sb.append("Cuota ").append(i + 1).append(": ").append(primera.plusMonths(i)).append(" · ").append(dinero(i == cuotas - 1 ? ultima : cuota)).append("\n");
            }
            return sb + "Total: " + dinero(total);
        }

        /** Aporte mensual para reunir el costo de los útiles a tiempo. */
        public static String ahorroParaUtiles(BigDecimal costo, BigDecimal ahorrado, int meses) {
            if (costo.signum() <= 0 || ahorrado.signum() < 0) throw new IllegalArgumentException("El costo debe ser mayor que cero y lo ahorrado no puede ser negativo.");
            if (meses < 1 || meses > 36) throw new IllegalArgumentException("Los meses deben estar entre 1 y 36.");
            BigDecimal falta = costo.subtract(ahorrado);
            if (falta.signum() <= 0) return "Ya reuniste el costo de los útiles (" + dinero(costo) + ").";
            return "Falta reunir " + dinero(falta) + ".\nAporte mensual durante " + meses + " meses: " + dinero(falta.divide(BigDecimal.valueOf(meses), 2, RoundingMode.UP));
        }

        /** Hora de acostarse según la edad y la hora de levantarse (rangos de referencia). */
        public static String horaDeAcostarse(int edad, LocalTime levantarse) {
            int min, max;
            if (edad >= 3 && edad <= 5) { min = 10; max = 13; }
            else if (edad >= 6 && edad <= 13) { min = 9; max = 11; }
            else if (edad >= 14 && edad <= 17) { min = 8; max = 10; }
            else throw new IllegalArgumentException("La edad debe estar entre 3 y 17 años.");
            return "Sueño recomendado a los " + edad + " años: entre " + min + " y " + max + " horas.\nPara levantarse a las " + levantarse
                    + ", debe estar dormido entre las " + levantarse.minusHours(max) + " y las " + levantarse.minusHours(min) + ".\nEs una referencia general, no un consejo médico.";
        }

        /** Tiempo orientativo de tareas por grado (regla de 10 minutos por grado). */
        public static String tiempoDeTareas(int grado) {
            if (grado < 1 || grado > 12) throw new IllegalArgumentException("El grado debe estar entre 1 y 12.");
            int minutos = Math.min(120, grado * 10);
            return "Para " + grado + ".º grado se sugiere cerca de " + minutos + " minutos diarios de tareas.\nEs la regla de 10 minutos por grado; si pasa mucho más, conviene hablar con el profesor.";
        }
    }

    // ------------------------------------------------------------------ DIRECTOR

    public static final class Director {
        private Director() { }

        /** Ocupación de las aulas a partir de «aula;capacidad;matriculados». */
        public static String ocupacionDeAulas(List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos un aula.");
            int cap = 0, mat = 0;
            List<String> llenas = new ArrayList<>();
            StringBuilder sb = new StringBuilder();
            for (String linea : lineas) {
                String[] p = partes(linea, 3);
                int c = (int) numero(p[1], linea), m = (int) numero(p[2], linea);
                if (c <= 0 || m < 0) throw new IllegalArgumentException("Capacidad o matrícula no válidas en: " + linea);
                cap += c;
                mat += m;
                if (m > c) llenas.add(p[0] + " (+" + (m - c) + ")");
                sb.append(p[0]).append(": ").append(m).append("/").append(c).append(" = ").append(redondear(m * 100.0 / c)).append(" %\n");
            }
            return sb + "Ocupación total: " + mat + "/" + cap + " = " + redondear(mat * 100.0 / cap) + " %\n"
                    + (llenas.isEmpty() ? "Ninguna aula está sobrepoblada." : "Sobrepobladas: " + String.join(", ", llenas) + ".");
        }

        /** Relación de estudiantes por docente frente a una meta. */
        public static String relacionEstudiantesDocente(int estudiantes, int docentes, int meta) {
            if (estudiantes < 0 || docentes <= 0 || meta <= 0) throw new IllegalArgumentException("Docentes y meta deben ser mayores que cero.");
            double r = redondear((double) estudiantes / docentes);
            int necesarios = (int) Math.ceil((double) estudiantes / meta);
            return "Relación: " + r + " estudiantes por docente (meta " + meta + ").\n"
                    + (r <= meta ? "Está dentro de la meta." : "Supera la meta: harían falta " + necesarios + " docentes (" + (necesarios - docentes) + " más).");
        }

        /** Estudiantes necesarios para cubrir los costos fijos. */
        public static String puntoDeEquilibrio(BigDecimal costosFijos, BigDecimal cuota, BigDecimal costoVariable) {
            if (costosFijos.signum() <= 0) throw new IllegalArgumentException("Los costos fijos deben ser mayores que cero.");
            BigDecimal margen = cuota.subtract(costoVariable);
            if (margen.signum() <= 0) throw new IllegalArgumentException("La cuota debe ser mayor que el costo por estudiante.");
            int n = costosFijos.divide(margen, 0, RoundingMode.CEILING).intValueExact();
            return "Margen por estudiante: " + dinero(margen) + "\nPunto de equilibrio: " + n + " estudiantes matriculados.\nCon cada estudiante adicional sobre ese punto, el centro gana " + dinero(margen) + " al mes.";
        }

        /** Cumplimiento de los días lectivos del año escolar. */
        public static String diasLectivos(int calendario, int feriados, int perdidos, int minimo) {
            if (calendario <= 0 || feriados < 0 || perdidos < 0 || minimo <= 0) throw new IllegalArgumentException("Los días deben ser números positivos.");
            int efectivos = calendario - feriados - perdidos;
            if (efectivos < 0) throw new IllegalArgumentException("Los feriados y los días perdidos superan los días del calendario.");
            double pct = redondear(efectivos * 100.0 / minimo);
            return "Días lectivos efectivos: " + efectivos + " de " + minimo + " requeridos (" + pct + " %).\n"
                    + (efectivos >= minimo ? "Cumple el mínimo con " + (efectivos - minimo) + " días de margen." : "Faltan " + (minimo - efectivos) + " días para cumplir el mínimo: conviene programar días de recuperación.");
        }

        /** Cobertura de horas por asignatura a partir de «asignatura;requeridas;asignadas». */
        public static String coberturaDeHoras(List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos una asignatura.");
            double req = 0, asig = 0;
            StringBuilder sb = new StringBuilder();
            for (String linea : lineas) {
                String[] p = partes(linea, 3);
                double r = numero(p[1], linea), a = numero(p[2], linea);
                if (r < 0 || a < 0) throw new IllegalArgumentException("Las horas no pueden ser negativas: " + linea);
                req += r;
                asig += a;
                double d = a - r;
                sb.append(p[0]).append(": ").append(d == 0 ? "cubierta" : d < 0 ? "faltan " + redondear(-d) + " h" : "sobran " + redondear(d) + " h").append("\n");
            }
            return sb + "Total: " + redondear(asig) + " h asignadas de " + redondear(req) + " h requeridas.";
        }
    }

    // ------------------------------------------------------------------ SECRETARÍA

    public static final class Secretaria {
        private Secretaria() { }

        /** Espera estimada en una fila de atención. */
        public static String esperaEnFila(int personas, double minutosPorTramite, int ventanillas) {
            if (personas < 0 || ventanillas <= 0) throw new IllegalArgumentException("Las ventanillas deben ser mayores que cero y las personas no pueden ser negativas.");
            positivo(minutosPorTramite, "El tiempo por trámite");
            int rondas = (int) Math.ceil((double) personas / ventanillas);
            double ultima = redondear(rondas * minutosPorTramite);
            return "Personas en fila: " + personas + " con " + ventanillas + (ventanillas == 1 ? " ventanilla" : " ventanillas") + ".\nLa última persona espera unos " + ultima + " min ("
                    + redondear(ultima / 60.0) + " h).\nEspera promedio aproximada: " + redondear(ultima / 2.0) + " min.";
        }

        /** Compara los requisitos del expediente con lo entregado (sin distinguir tildes ni mayúsculas). */
        public static String expedienteCompleto(List<String> requisitos, List<String> entregados) {
            if (requisitos.isEmpty()) throw new IllegalArgumentException("Escribe los requisitos del expediente.");
            List<String> hechos = entregados.stream().map(ReglasPorRol::sinTildes).toList();
            List<String> faltan = requisitos.stream().filter(r -> !hechos.contains(sinTildes(r))).toList();
            int cumplidos = requisitos.size() - faltan.size();
            return "Entregados: " + cumplidos + " de " + requisitos.size() + " (" + redondear(cumplidos * 100.0 / requisitos.size()) + " %).\n"
                    + (faltan.isEmpty() ? "El expediente está completo." : "Faltan: " + String.join(", ", faltan) + ".");
        }

        /** Horarios de citas dentro de una franja de atención. */
        public static String agendaDeCitas(LocalTime inicio, LocalTime fin, int duracion, int pausa) {
            if (!fin.isAfter(inicio)) throw new IllegalArgumentException("La hora final debe ser posterior a la inicial.");
            if (duracion < 5 || duracion > 120 || pausa < 0 || pausa > 60) throw new IllegalArgumentException("Duración (5-120 min) o pausa (0-60 min) no válidas.");
            StringBuilder sb = new StringBuilder();
            int n = 0;
            for (LocalTime t = inicio; !t.plusMinutes(duracion).isAfter(fin) && t.plusMinutes(duracion).isAfter(t); t = t.plusMinutes(duracion + pausa)) {
                n++;
                sb.append(n).append(". ").append(t).append(" - ").append(t.plusMinutes(duracion)).append("\n");
            }
            if (n == 0) throw new IllegalArgumentException("La franja es más corta que una cita.");
            return sb + "Citas posibles: " + n;
        }

        /** Cuadre de caja: fondo inicial más cobros contra el efectivo contado. */
        public static String cuadreDeCaja(BigDecimal fondo, List<String> cobros, BigDecimal contado) {
            if (fondo.signum() < 0 || contado.signum() < 0) throw new IllegalArgumentException("El fondo y el efectivo contado no pueden ser negativos.");
            BigDecimal suma = BigDecimal.ZERO;
            for (String c : cobros) {
                BigDecimal v = BigDecimal.valueOf(numero(c, "los cobros"));
                if (v.signum() < 0) throw new IllegalArgumentException("Un cobro no puede ser negativo: " + c);
                suma = suma.add(v);
            }
            BigDecimal esperado = fondo.add(suma);
            BigDecimal dif = contado.subtract(esperado);
            return "Cobros: " + cobros.size() + " por " + dinero(suma) + "\nEfectivo esperado (fondo + cobros): " + dinero(esperado) + "\nEfectivo contado: " + dinero(contado) + "\n"
                    + (dif.signum() == 0 ? "La caja cuadra." : dif.signum() > 0 ? "Sobrante de " + dinero(dif) + ". Revise si falta registrar un cobro." : "Faltante de " + dinero(dif.negate()) + ". Vuelva a contar y revise los recibos.");
        }

        /** Documentos vencidos y por vencer a partir de «documento;fecha de vencimiento». */
        public static String vencimientos(LocalDate hoy, int diasAviso, List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos un documento.");
            if (diasAviso < 1 || diasAviso > 365) throw new IllegalArgumentException("Los días de aviso deben estar entre 1 y 365.");
            List<String> vencidos = new ArrayList<>(), proximos = new ArrayList<>(), vigentes = new ArrayList<>();
            for (String linea : lineas) {
                String[] p = partes(linea, 2);
                long d = ChronoUnit.DAYS.between(hoy, fecha(p[1], linea));
                if (d < 0) vencidos.add(p[0] + " (venció hace " + (-d) + " días)");
                else if (d <= diasAviso) proximos.add(p[0] + " (vence en " + d + (d == 1 ? " día)" : " días)"));
                else vigentes.add(p[0]);
            }
            return "Vencidos: " + (vencidos.isEmpty() ? "ninguno" : String.join("; ", vencidos))
                    + "\nPor vencer en " + diasAviso + " días: " + (proximos.isEmpty() ? "ninguno" : String.join("; ", proximos))
                    + "\nVigentes: " + (vigentes.isEmpty() ? "ninguno" : String.join("; ", vigentes));
        }
    }

    // ------------------------------------------------------------------ GENERALES (varios roles)

    public static final class General {
        private General() { }

        private static final String[] UNIDADES = {"cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez", "once", "doce",
                "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve", "veinte", "veintiuno", "veintidós", "veintitrés",
                "veinticuatro", "veinticinco", "veintiséis", "veintisiete", "veintiocho", "veintinueve"};
        private static final String[] DECENAS = {"", "", "", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"};
        private static final String[] CENTENAS = {"", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos",
                "setecientos", "ochocientos", "novecientos"};

        /** Número entero de 0 a 999 en letras; {@code apocope} usa «un» en lugar de «uno» (para mil y millones). */
        private static String hasta999(int n, boolean apocope) {
            if (n == 100) return "cien";
            StringBuilder sb = new StringBuilder();
            int c = n / 100, r = n % 100;
            if (c > 0) sb.append(CENTENAS[c]);
            if (r > 0) {
                if (sb.length() > 0) sb.append(' ');
                String texto;
                if (r < 30) texto = UNIDADES[r];
                else texto = DECENAS[r / 10] + (r % 10 == 0 ? "" : " y " + UNIDADES[r % 10]);
                if (apocope) {
                    if (texto.endsWith("veintiuno")) texto = texto.substring(0, texto.length() - 9) + "veintiún";
                    else if (texto.endsWith("uno")) texto = texto.substring(0, texto.length() - 3) + "un";
                }
                sb.append(texto);
            }
            return sb.toString();
        }

        /** Entero de 0 a 999 999 999 en letras (español). */
        public static String enLetras(long n) { return enLetras(n, false); }

        /** Igual que {@link #enLetras(long)}; con {@code apocopeFinal} termina en «un»/«veintiún» (para decir «un peso»). */
        private static String enLetras(long n, boolean apocopeFinal) {
            if (n < 0 || n > 999_999_999L) throw new IllegalArgumentException("El monto debe estar entre 0 y 999,999,999.");
            if (n == 0) return "cero";
            long millones = n / 1_000_000, miles = (n / 1000) % 1000, resto = n % 1000;
            StringBuilder sb = new StringBuilder();
            if (millones > 0) sb.append(millones == 1 ? "un millón" : hasta999((int) millones, true) + " millones");
            if (miles > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(miles == 1 ? "mil" : hasta999((int) miles, true) + " mil");
            }
            if (resto > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(hasta999((int) resto, apocopeFinal));
            }
            return sb.toString();
        }

        /** Monto en pesos dominicanos escrito en letras, para recibos y cheques. */
        public static String montoEnLetras(BigDecimal monto) {
            if (monto.signum() < 0) throw new IllegalArgumentException("El monto no puede ser negativo.");
            BigDecimal m = monto.setScale(2, RoundingMode.HALF_UP);
            long pesos = m.toBigInteger().longValueExact();
            int centavos = m.remainder(BigDecimal.ONE).movePointRight(2).intValue();
            String letras = enLetras(pesos, true);
            String texto = letras.substring(0, 1).toUpperCase(Locale.ROOT) + letras.substring(1);
            String moneda = pesos == 1 ? "peso" : (pesos >= 1_000_000 && pesos % 1_000_000 == 0 ? "de pesos" : "pesos");
            return texto + " " + moneda + " con " + String.format("%02d", centavos) + "/100 (" + dinero(m) + ")";
        }

        /** Tiempo estimado de evacuación según personas, salidas y flujo por salida. */
        public static String simulacroDeEvacuacion(int personas, int salidas, double personasPorMinutoPorSalida, double metaMinutos) {
            if (personas <= 0 || salidas <= 0) throw new IllegalArgumentException("Las personas y las salidas deben ser mayores que cero.");
            positivo(personasPorMinutoPorSalida, "El flujo por salida");
            positivo(metaMinutos, "La meta de tiempo");
            double minutos = redondear(personas / (salidas * personasPorMinutoPorSalida));
            boolean cumple = minutos <= metaMinutos;
            int salidasNecesarias = (int) Math.ceil(personas / (metaMinutos * personasPorMinutoPorSalida));
            return "Tiempo estimado de evacuación: " + minutos + " min (meta " + metaMinutos + " min).\n"
                    + (cumple ? "Cumple la meta con " + salidas + (salidas == 1 ? " salida." : " salidas.")
                            : "No cumple: harían falta " + salidasNecesarias + " salidas (" + (salidasNecesarias - salidas) + " más) o mejorar el flujo.")
                    + "\nEs una estimación con un flujo constante; confírmela con un simulacro real.";
        }

        /** Artículos del botiquín que hay que reponer, a partir de «artículo;existencia;mínimo». */
        public static String controlDeBotiquin(List<String> lineas) {
            if (lineas.isEmpty()) throw new IllegalArgumentException("Escribe al menos un artículo.");
            List<String> agotados = new ArrayList<>(), bajos = new ArrayList<>();
            int ok = 0;
            for (String linea : lineas) {
                String[] p = partes(linea, 3);
                double existencia = numero(p[1], linea), minimo = numero(p[2], linea);
                if (existencia < 0 || minimo < 0) throw new IllegalArgumentException("Las cantidades no pueden ser negativas: " + linea);
                if (existencia == 0) agotados.add(p[0]);
                else if (existencia < minimo) bajos.add(p[0] + " (faltan " + redondear(minimo - existencia) + ")");
                else ok++;
            }
            return "Agotados: " + (agotados.isEmpty() ? "ninguno" : String.join(", ", agotados))
                    + "\nPor debajo del mínimo: " + (bajos.isEmpty() ? "ninguno" : String.join(", ", bajos))
                    + "\nEn orden: " + ok + " de " + lineas.size();
        }

        /** Adultos necesarios para una salida según el nivel del grupo (razones de referencia). */
        public static String supervisionDeExcursion(int estudiantes, String nivel) {
            if (estudiantes <= 0) throw new IllegalArgumentException("Los estudiantes deben ser mayores que cero.");
            int razon = switch (nivel) {
                case "Inicial" -> 8;
                case "Primaria baja (1.º a 3.º)" -> 10;
                case "Primaria alta (4.º a 6.º)" -> 15;
                case "Secundaria" -> 20;
                default -> throw new IllegalArgumentException("Nivel no válido: " + nivel);
            };
            int adultos = (int) Math.ceil((double) estudiantes / razon);
            return "Razón de referencia en " + nivel + ": 1 adulto por cada " + razon + " estudiantes.\nPara " + estudiantes + " estudiantes se necesitan al menos "
                    + adultos + (adultos == 1 ? " adulto" : " adultos") + " (incluya además a quien coordina la salida).\nEs una referencia: el reglamento del centro manda.";
        }

        /** Reparte un total de estudiantes en grupos del mismo tamaño (o con diferencia de uno). */
        public static String repartoEnGrupos(int estudiantes, int maximoPorGrupo) {
            if (estudiantes <= 0 || maximoPorGrupo <= 0) throw new IllegalArgumentException("Los estudiantes y el máximo por grupo deben ser mayores que cero.");
            int grupos = (int) Math.ceil((double) estudiantes / maximoPorGrupo);
            int base = estudiantes / grupos, extra = estudiantes % grupos;
            StringBuilder sb = new StringBuilder("Grupos necesarios: " + grupos + "\n");
            for (int i = 1; i <= grupos; i++) sb.append("Grupo ").append(i).append(": ").append(i <= extra ? base + 1 : base).append("\n");
            return sb + "Total: " + estudiantes + " estudiantes (máximo " + maximoPorGrupo + " por grupo).";
        }

        /** Peso de la mochila frente al peso del estudiante (referencia: no pasar del 10 %). */
        public static String pesoDeMochila(double pesoEstudianteKg, double pesoMochilaKg) {
            positivo(pesoEstudianteKg, "El peso del estudiante");
            if (pesoMochilaKg < 0) throw new IllegalArgumentException("El peso de la mochila no puede ser negativo.");
            double pct = redondear(pesoMochilaKg * 100.0 / pesoEstudianteKg);
            double recomendado = redondear(pesoEstudianteKg * 0.10);
            String base = "La mochila pesa " + redondear(pesoMochilaKg) + " kg: " + pct + " % del peso del estudiante (referencia: hasta " + recomendado + " kg, el 10 %).\n";
            return base + (pesoMochilaKg <= recomendado ? "Está dentro de lo recomendado."
                    : "Está por encima de lo recomendado por " + redondear(pesoMochilaKg - recomendado) + " kg. Conviene llevar solo lo del día y repartir el peso.")
                    + "\nEs una referencia general, no un consejo médico.";
        }

        /** Hora de salir de casa y de despertarse para llegar a tiempo. */
        public static String tiempoDeTraslado(LocalTime llegada, int minutosViaje, int minutosPreparacion, int minutosColchon) {
            if (minutosViaje <= 0 || minutosViaje > 240) throw new IllegalArgumentException("El tiempo de viaje debe estar entre 1 y 240 minutos.");
            if (minutosPreparacion < 0 || minutosPreparacion > 240 || minutosColchon < 0 || minutosColchon > 120)
                throw new IllegalArgumentException("La preparación (0-240 min) o el colchón (0-120 min) no son válidos.");
            LocalTime salida = llegada.minusMinutes((long) minutosViaje + minutosColchon);
            LocalTime despertar = salida.minusMinutes(minutosPreparacion);
            return "Salir de casa a las " + salida + " (viaje de " + minutosViaje + " min y " + minutosColchon + " min de colchón).\nDespertarse a las " + despertar
                    + " (" + minutosPreparacion + " min para prepararse).\nLlegada prevista: " + llegada + ".";
        }

        /** Resmas y costo de papel del centro (mes lectivo y año de 10 meses). */
        public static String consumoDePapel(int estudiantes, int hojasPorEstudianteAlMes, int hojasPorResma, BigDecimal precioResma) {
            if (estudiantes <= 0 || hojasPorResma <= 0) throw new IllegalArgumentException("Los estudiantes y las hojas por resma deben ser mayores que cero.");
            if (hojasPorEstudianteAlMes < 1 || hojasPorEstudianteAlMes > 30)
                throw new IllegalArgumentException("Las hojas por estudiante al mes deben estar entre 1 y 30 (revise el dato).");
            if (precioResma.signum() <= 0) throw new IllegalArgumentException("El precio de la resma debe ser mayor que cero.");
            long hojas = (long) estudiantes * hojasPorEstudianteAlMes;
            long resmas = (hojas + hojasPorResma - 1) / hojasPorResma;
            BigDecimal mensual = precioResma.multiply(BigDecimal.valueOf(resmas));
            return "Hojas al mes: " + hojas + "\nResmas necesarias: " + resmas + " al mes\nCosto mensual: " + dinero(mensual)
                    + "\nCosto en 10 meses lectivos: " + dinero(mensual.multiply(BigDecimal.TEN));
        }

        /** Días hábiles (lunes a viernes) entre dos fechas, ambas incluidas, sin contar los feriados indicados. */
        public static String diasHabiles(LocalDate desde, LocalDate hasta, List<String> feriados) {
            if (hasta.isBefore(desde)) throw new IllegalArgumentException("La fecha final debe ser igual o posterior a la inicial.");
            if (ChronoUnit.DAYS.between(desde, hasta) > 3660) throw new IllegalArgumentException("El rango no puede pasar de 10 años.");
            java.util.Set<LocalDate> excluidos = new java.util.HashSet<>();
            for (String f : feriados) excluidos.add(fecha(f, "los feriados"));
            int habiles = 0, finesDeSemana = 0, feriadosEnLaborables = 0;
            for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
                boolean finde = d.getDayOfWeek().getValue() >= 6;
                if (finde) finesDeSemana++;
                else if (excluidos.contains(d)) feriadosEnLaborables++;
                else habiles++;
            }
            long total = ChronoUnit.DAYS.between(desde, hasta) + 1;
            return "Días del rango: " + total + "\nFines de semana: " + finesDeSemana + "\nFeriados en días laborables: " + feriadosEnLaborables + "\nDías hábiles: " + habiles;
        }
    }
}
