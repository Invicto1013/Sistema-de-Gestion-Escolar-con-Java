package com.unev.sige.model;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Asistente virtual de ayuda de SIGE. No usa servicios externos ni inteligencia artificial en línea: es una base de
 * ayuda escrita a partir del manual de usuario, la bitácora de incidentes y las reglas reales del sistema, y busca el
 * tema que mejor coincide con la pregunta (sin importar mayúsculas, acentos ni signos). Así responde igual en la web
 * y en el escritorio, funciona sin conexión y nunca recibe datos de estudiantes ni contraseñas: solo texto de ayuda.
 */
public final class AsistenteVirtual {

    /** Longitud máxima que se analiza de una pregunta (el resto se ignora). */
    public static final int MAX_PREGUNTA = 200;

    /** Respuesta: un título, el texto y preguntas relacionadas que la persona puede pulsar. */
    public record Respuesta(String id, String titulo, String texto, List<String> sugerencias) { }

    private record Tema(String id, String titulo, String texto, List<String> claves, List<String> relacionadas) { }

    private static final List<Tema> TEMAS = List.of(
            tema("entrar", "Cómo entrar al sistema",
                    "Abre la web de SIGE o la aplicación de escritorio, escribe tu correo y tu contraseña y pulsa «Entrar». Si tu cuenta tiene verificación en dos pasos, escribe el código de 6 dígitos de tu aplicación autenticadora. Si es tu primer acceso con una contraseña temporal, el sistema te pedirá cambiarla.",
                    "entrar;iniciar sesion;login;ingresar;acceder;abrir sesion;no puedo entrar;como entro;correo y contrasena",
                    "Olvidé mi contraseña;Mi cuenta está bloqueada;Código de verificación en dos pasos"),
            tema("olvide-clave", "Olvidé mi contraseña",
                    "Pide al administrador que restablezca tu contraseña (Usuarios y Solicitudes). Te dará una contraseña temporal y, al entrar, el sistema te pedirá crear una nueva. Por seguridad, nadie del equipo te pedirá tu contraseña: nunca la compartas.",
                    "contrasena;contrasena olvidada;olvide contrasena;olvide mi clave;recuperar contrasena;restablecer contrasena;resetear contrasena;perdi mi contrasena;cambiar contrasena;clave olvidada;no recuerdo mi contrasena",
                    "Requisitos de la contraseña;Mi cuenta está bloqueada;Cómo entrar al sistema"),
            tema("cuenta-bloqueada", "Mi cuenta está bloqueada",
                    "Después de varios intentos fallidos la cuenta se bloquea un tiempo para protegerla. Espera unos minutos y vuelve a intentar con calma, revisando que el correo esté bien escrito y las mayúsculas desactivadas. Si sigue igual, pide al administrador que restablezca tu contraseña o revise si tu cuenta está activa.",
                    "bloqueada;bloqueado;cuenta bloqueada;demasiados intentos;intentos fallidos;cuenta desactivada;usuario inactivo;no me deja entrar;credenciales incorrectas;contrasena incorrecta",
                    "Olvidé mi contraseña;Cómo entrar al sistema;Código de verificación en dos pasos"),
            tema("requisitos-clave", "Requisitos de la contraseña",
                    "La contraseña debe tener mínimo " + PoliticaContrasena.LONGITUD_MINIMA + " caracteres, con al menos una letra y un número, y no puede ser una clave muy común (como password1). Elige una frase que solo tú conozcas y no la repitas en otros sitios.",
                    "requisitos contrasena;contrasena demasiado comun;contrasena debil;contrasena no valida;como debe ser la contrasena;minimo caracteres;clave segura;contrasena segura;politica de contrasena",
                    "Olvidé mi contraseña;Cómo entrar al sistema"),
            tema("dos-pasos", "Código de verificación en dos pasos",
                    "Si tu cuenta tiene verificación en dos pasos, después de la contraseña escribe el código de 6 dígitos que muestra tu aplicación autenticadora; cambia cada pocos segundos. Si el código no funciona, revisa que la hora de tu teléfono esté en automático. Si perdiste el teléfono, pide al administrador que te ayude a recuperar el acceso.",
                    "dos pasos;2fa;verificacion;codigo de 6 digitos;autenticador;codigo de verificacion;codigo no funciona;google authenticator",
                    "Mi cuenta está bloqueada;Cómo entrar al sistema"),
            tema("sin-conexion-bd", "«No se pudo conectar con la base de datos»",
                    "Ese mensaje significa que SIGE no llega a la base de datos. En el escritorio: revisa tu conexión a internet y que los datos de conexión sean correctos; si los cambiaste, vuelve a ejecutar «empaquetar.bat» para que el instalador lleve la configuración nueva. En la web: espera unos segundos y recarga, porque el servicio gratuito se duerme tras 15 minutos sin uso. Si continúa, avisa al administrador con la hora exacta del error.",
                    "no se pudo conectar;base de datos;conexion mysql;verifica la conexion;error de conexion;sin conexion;tidb;mysql;no carga datos;servidor no responde;error al conectar",
                    "La página tarda en abrir;No puedo guardar una nota;Aula virtual"),
            tema("pagina-lenta", "La página tarda en abrir",
                    "El servicio gratuito donde vive SIGE se duerme tras 15 minutos sin uso. La primera visita puede tardar unos segundos mientras despierta: espera y recarga. Una vez abierta, funciona con normalidad.",
                    "tarda;lento;lenta;demora;se queda cargando;cargando;tarda en abrir;no abre;se congela;despierta;render",
                    "«No se pudo conectar con la base de datos»;Aula virtual"),
            tema("nota-no-guarda", "No puedo guardar una nota",
                    "Lo más común es que el período esté cerrado: sus notas quedan bloqueadas y solo el administrador puede corregirlas (con un motivo obligatorio). Si el período está abierto, revisa que cada nota esté entre 0 y 100 y que estés en tu sección. Si aparece «Verifica la conexión», mira la respuesta sobre la base de datos.",
                    "no puedo guardar;no guarda la nota;guardar nota;guardar calificaciones;nota bloqueada;calificacion bloqueada;no deja poner notas;no se guardan las notas;error al guardar nota",
                    "Corregir una nota de un período cerrado;Cómo se calcula la nota final;Cerrar un período"),
            tema("nota-final", "Cómo se calcula la nota final",
                    "La nota final se calcula sola: parcial 1 vale 30 %, parcial 2 vale 30 % y el examen final vale 40 %. La nota literal también se calcula sola, y se aprueba con 70 o más. Si necesitas saber cuánto te falta en el examen final, usa la herramienta «Nota necesaria en el examen final».",
                    "nota final;como se calcula;calcular nota;porcentaje;parcial;examen final;aprobar;aprobado;reprobado;nota minima;70;literal;promedio",
                    "Herramientas escolares;No puedo guardar una nota;Boleta de calificaciones"),
            tema("corregir-nota", "Corregir una nota de un período cerrado",
                    "Solo el administrador, y únicamente en la versión web: Calificaciones, sobre un período cerrado, cambia las notas, escribe el motivo (de 10 a 300 caracteres) y guarda. Queda registrada la nota anterior, la nueva, el motivo y quién lo hizo, y se puede ver en Auditoría.",
                    "corregir nota;cambiar nota;correccion de nota;nota equivocada;error en la nota;modificar calificacion;periodo cerrado;nota mal puesta",
                    "Reabrir un período;Auditoría;No puedo guardar una nota"),
            tema("cerrar-periodo", "Cerrar un período",
                    "En Períodos pulsa «Cerrar período», revisa la vista previa (cuántos aprueban, reprueban o quedan incompletos), marca la confirmación y confirma. Se guarda el historial académico de cada estudiante y las notas quedan bloqueadas.",
                    "cerrar periodo;cierre de periodo;cerrar el periodo;terminar periodo;cerrar semestre;finalizar periodo;historial academico",
                    "Reabrir un período;Corregir una nota de un período cerrado"),
            tema("reabrir-periodo", "Reabrir un período",
                    "En Períodos, escribe un motivo (mínimo 10 caracteres), marca «Confirmar» y pulsa «Reabrir». Queda registrado en la auditoría. Hazlo solo si de verdad hace falta, porque desbloquea las notas.",
                    "reabrir periodo;abrir periodo;reabrir;periodo abierto;volver a abrir;desbloquear notas",
                    "Cerrar un período;Corregir una nota de un período cerrado;Auditoría"),
            tema("matricular", "No puedo matricular o inscribirme",
                    "Para inscribir a un estudiante debe existir un período abierto y la sección debe tener cupo. El administrador matricula desde Inscripciones; los estudiantes pueden inscribirse solos en la web, en secciones con cupo y dentro de un período abierto. Si no aparece la sección, revisa su cupo, su horario y que no choque con otra.",
                    "matricular;matricula;inscribir;inscripcion;inscripciones;inscribirme;cupo;seccion llena;no hay cupo;agregar materia;no puedo inscribirme",
                    "Crear una sección o asignatura;Choque de horarios;Cerrar un período"),
            tema("secciones", "Crear una sección o asignatura",
                    "El administrador crea la asignatura en Asignaturas (vinculándola a un área y a grados) y después crea la sección en Secciones: asigna docente, aula, horario y cupo. Para que se pueda matricular, debe haber un período abierto.",
                    "crear seccion;crear asignatura;nueva materia;nueva seccion;asignar docente;asignar aula;horario de seccion;agregar asignatura;crear materia",
                    "No puedo matricular o inscribirme;Choque de horarios"),
            tema("choque-horario", "Choque de horarios",
                    "SIGE avisa cuando dos secciones se pisan en día y hora, o cuando un docente o un aula quedan ocupados dos veces. La herramienta «Choque de horarios» (en Herramientas) te deja comprobarlo antes de asignar. Cambia la hora, el aula o el docente hasta que no haya conflicto.",
                    "choque de horario;horarios chocan;se solapan;conflicto de horario;mismo horario;horario repetido;solapamiento",
                    "No puedo matricular o inscribirme;Herramientas escolares"),
            tema("asistencia", "Asistencia",
                    "El profesor marca presentes y ausentes por fecha en Asistencia. El estudiante y su padre o tutor ven el porcentaje por asignatura en Mi asistencia. Si falta una fecha, el profesor debe registrarla; la herramienta «Asistencia semestral» calcula el porcentaje.",
                    "asistencia;presente;ausente;ausencias;faltas;pasar lista;marcar asistencia;porcentaje de asistencia;inasistencia",
                    "Herramientas escolares;Cómo se calcula la nota final"),
            tema("boleta", "Boleta de calificaciones",
                    "El estudiante (y su padre o tutor) la consulta en «Boleta»; muestra las materias del período con sus notas finales y literales. Si falta una nota, el profesor aún no la ha registrado o el período no se ha cerrado.",
                    "boleta;boletin;reporte de notas;ver mis notas;mis calificaciones;consultar notas;historial;record de notas;descargar boleta",
                    "Cómo se calcula la nota final;Padres: ver a mis hijos"),
            tema("padres", "Padres: ver a mis hijos",
                    "En «Mis hijos» aparecen los estudiantes que el administrador vinculó a tu cuenta; solo ves los datos de tus hijos. Si falta alguno, pide al administrador que lo vincule. Los padres usan las mismas herramientas que los estudiantes.",
                    "mis hijos;padre;madre;tutor;vincular hijo;no aparece mi hijo;hijo no aparece;ver notas de mi hijo;representante",
                    "Boleta de calificaciones;Asistencia"),
            tema("cuentas-nuevas", "Aprobar cuentas y cambiar roles",
                    "El administrador gestiona esto en «Usuarios y Solicitudes»: aprueba cuentas nuevas, cambia roles, activa o desactiva cuentas y restablece contraseñas. Los roles son administrador, director, secretaría, profesor, estudiante y padre o tutor.",
                    "aprobar cuenta;cuenta nueva;solicitud;solicitudes;crear usuario;cambiar rol;activar cuenta;desactivar cuenta;registrar usuario;nuevo usuario;cuenta pendiente",
                    "Qué puede ver cada rol;Olvidé mi contraseña"),
            tema("roles", "Qué puede ver cada rol",
                    "El administrador ve todo. El profesor trabaja sus secciones, notas y asistencia; el director ve lo del profesor y lo de su cargo; el estudiante ve sus materias, notas, asistencia y boleta; el padre ve lo del estudiante de sus hijos; secretaría atiende la parte administrativa. Si te falta una opción, probablemente tu rol no la incluye: consulta al administrador.",
                    "rol;roles;permisos;que puede ver;no veo la opcion;no me aparece;acceso denegado;sin permiso;director;secretaria;falta una opcion;no tengo acceso",
                    "Aprobar cuentas y cambiar roles;Herramientas escolares"),
            tema("herramientas", "Herramientas escolares",
                    "En «Herramientas» (web y escritorio) hay un catálogo de calculadoras y validadores escolares: promedio, nota necesaria, créditos, asistencia, horarios y mucho más. «Calcular» solo consulta; «Calcular y guardar» guarda el cálculo para verlo después y descargarlo en PDF. Cada rol ve las que le corresponden y el administrador ve todas. Si un dato no se puede interpretar, se muestra un mensaje claro.",
                    "herramientas;calculadora;calculadoras;calcular;validador;catalogo;nota necesaria;herramientas escolares;registros guardados;cuadro de honor",
                    "Cómo se calcula la nota final;Asistencia;Choque de horarios"),
            tema("aula", "Aula virtual",
                    "Entra desde el botón del SIGE: el acceso es directo, sin escribir otra contraseña. El profesor publica tareas, materiales y anuncios, califica entregas y responde comentarios; el estudiante ve las tareas y sube sus entregas. Si tarda en abrir, el servicio se duerme tras 15 minutos sin uso: espera unos segundos y reintenta.",
                    "aula;aula virtual;tareas;tarea;entrega;entregas;subir tarea;material;anuncios;sso;no abre el aula;clase virtual",
                    "La página tarda en abrir;Asistencia"),
            tema("auditoria", "Auditoría",
                    "El administrador consulta en Auditoría quién hizo qué y cuándo: filtra por texto, acción, resultado y fechas. En la web, «Exportar resultados CSV» descarga un archivo que abre directo en Excel; en el escritorio puedes exportar la tabla a PDF. Las horas se muestran en hora de República Dominicana (-04:00).",
                    "auditoria;quien hizo;registro de acciones;bitacora;historial de cambios;exportar csv;hora no coincide;zona horaria;hora de auditoria",
                    "Corregir una nota de un período cerrado;Tablas del escritorio"),
            tema("tablas", "Tablas del escritorio",
                    "En Secciones, Asignaturas, Períodos, Auditoría e Historial de sesiones puedes buscar escribiendo (sin importar acentos ni mayúsculas), ordenar con un clic en el encabezado, elegir 10, 25 o 50 filas por página y exportar a PDF todas las filas que cumplen la búsqueda.",
                    "buscar en tabla;ordenar;filtrar;paginas;exportar pdf;pdf;tabla;filas por pagina;escritorio",
                    "Auditoría;Crear una sección o asignatura"),
            tema("acceso-qr", "Entrar con un código QR",
                    "En la pantalla de inicio hay un enlace «Entrar con un código QR». Muestra un QR que abre la web de SIGE al escanearlo con la cámara del teléfono; después inicias sesión con tu correo y contraseña. El QR solo contiene la dirección del sitio: no guarda sesiones ni claves, y puedes imprimirlo para carteles.",
                    "qr;codigo qr;escanear;camara;entrar desde el telefono;telefono;movil;celular;cartel",
                    "Cómo entrar al sistema;Instalar SIGE en el teléfono"),
            tema("instalar-movil", "Instalar SIGE en el teléfono",
                    "SIGE se puede instalar como aplicación desde el navegador del teléfono: abre la web, usa el menú del navegador y elige «Agregar a la pantalla de inicio» o «Instalar aplicación». Funciona mejor con conexión; sin ella solo se conservan los estilos.",
                    "instalar;instalar app;aplicacion movil;pwa;pantalla de inicio;app del telefono;descargar app;aplicacion",
                    "Entrar con un código QR;Descargar la aplicación de escritorio"),
            tema("escritorio", "Descargar la aplicación de escritorio",
                    "En la página de Releases del proyecto en GitHub hay un archivo comprimido por sistema (Windows, Linux o macOS): descárgalo, descomprímelo y ejecuta la aplicación. En Windows se genera con «empaquetar.bat». La aplicación de escritorio y la web comparten los mismos datos.",
                    "descargar;escritorio;ejecutable;instalador;zip;windows;linux;macos;exe;release;empaquetar;descargar sige",
                    "Instalar SIGE en el teléfono;Versión de SIGE;«No se pudo conectar con la base de datos»"),
            tema("tema-oscuro", "Modo oscuro y accesibilidad",
                    "En la barra superior puedes cambiar entre modo claro y oscuro, y en el menú de ajustes hay opciones de visión (como alto contraste), estaciones y movimiento reducido. SIGE respeta tu configuración de movimiento reducido del sistema.",
                    "modo oscuro;oscuro;claro;tema;alto contraste;accesibilidad;letra grande;daltonismo;vision;movimiento reducido;colores",
                    "Citas bíblicas;Instalar SIGE en el teléfono"),
            tema("citas", "Citas bíblicas",
                    "El botón del libro abierto de la barra superior muestra una cita de la Reina-Valera 1909 (más de cien). Desaparece sola a los 10 segundos, y se cierra antes con la × o con Esc. Aparece una vez al abrir la sesión: para que no salga sola, pulsa «No mostrar solas»; el botón sigue funcionando.",
                    "cita;citas;biblia;versiculo;versiculos;mensaje emergente;emergente;reina valera;no mostrar solas;cita biblica",
                    "Modo oscuro y accesibilidad"),
            tema("version", "Versión de SIGE",
                    "La versión aparece en «Acerca de» (botón de información de la barra superior) y en la dirección /version del sitio. Cada versión tiene su documento de novedades en la carpeta docs del proyecto y su registro en el historial de cambios.",
                    "version;acerca de;novedades;que hay de nuevo;actualizacion;actualizar;cambios;creditos;quien lo hizo;autor",
                    "Descargar la aplicación de escritorio"),
            tema("planes", "Planes de servicio",
                    "SIGE tiene planes de servicio para centros educativos, con sus límites y precios explicados en la página de planes y en el documento «Planes de servicio». Para contratar o cambiar de plan, contacta al equipo de SIGE.",
                    "plan;planes;precio;precios;costo;cuanto cuesta;pagar;suscripcion;licencia;contratar;gratis",
                    "Versión de SIGE;Soporte y contacto"),
            tema("soporte", "Soporte y contacto",
                    "Para problemas de cuenta, contraseñas o permisos, escribe al administrador de tu centro. Si el error es del sistema, anota qué estabas haciendo, el mensaje exacto y la hora, y envíaselo: así se encuentra más rápido la causa. Nunca envíes tu contraseña ni tu código de verificación.",
                    "soporte;contacto;ayuda;reportar error;error;falla;problema;bug;no funciona;contactar;administrador;a quien le escribo",
                    "«No se pudo conectar con la base de datos»;Mi cuenta está bloqueada"),
            tema("privacidad", "Privacidad de mis datos",
                    "Cada persona ve solo lo que su rol permite, y los padres solo ven a sus hijos. Las contraseñas se guardan cifradas y nunca se muestran. El administrador puede revisar en Auditoría qué se hizo y cuándo. Este asistente funciona dentro de SIGE y no envía tus preguntas a servicios externos.",
                    "privacidad;datos personales;seguridad;mis datos;quien ve mis datos;proteccion de datos;cifrado;confidencial;seguro",
                    "Qué puede ver cada rol;Auditoría"));

    private static final Set<String> RELLENO = Set.of("que", "como", "para", "por", "con", "una", "uno", "los", "las", "del", "mis",
            "mas", "pero", "esta", "este", "puedo", "hago", "quiero", "necesito", "donde", "cual", "cuando", "algo", "hay", "ayuda", "favor");

    private static final List<String> SALUDOS = List.of("hola", "buenas", "buenos dias", "buenas tardes", "buenas noches", "saludos", "hey");
    private static final List<String> GRACIAS = List.of("gracias", "muchas gracias", "te lo agradezco", "perfecto gracias", "excelente gracias");

    private AsistenteVirtual() { }

    private static Tema tema(String id, String titulo, String texto, String claves, String relacionadas) {
        return new Tema(id, titulo, texto, List.of(claves.split(";")), List.of(relacionadas.split(";")));
    }

    /** Minúsculas, sin acentos ni signos, con espacios simples. */
    static String normalizar(String t) {
        if (t == null) return "";
        String s = t.length() > MAX_PREGUNTA ? t.substring(0, MAX_PREGUNTA) : t;
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
        return s.replaceAll("[^a-z0-9]+", " ").trim();
    }

    /** Preguntas de ejemplo para mostrar al abrir el asistente. */
    public static List<String> preguntasSugeridas() {
        return List.of("Olvidé mi contraseña", "No puedo guardar una nota", "La página tarda en abrir",
                "Cómo se calcula la nota final", "No puedo matricular o inscribirme", "Qué puede ver cada rol");
    }

    /** Saludo con el que el asistente se presenta. */
    public static String presentacion() {
        return "¡Hola! Soy el asistente virtual de SIGE. Cuéntame qué problema tienes o qué quieres hacer, y te explico paso a paso. "
                + "Por tu seguridad, nunca escribas aquí tu contraseña ni tus códigos.";
    }

    /** Títulos de todos los temas de ayuda, en orden. */
    public static List<String> titulos() {
        List<String> t = new ArrayList<>();
        for (Tema x : TEMAS) t.add(x.titulo());
        return List.copyOf(t);
    }

    /** Cantidad de temas de ayuda. */
    public static int cantidadDeTemas() {
        return TEMAS.size();
    }

    /** Responde a una pregunta escrita en lenguaje normal. Nunca devuelve {@code null}. */
    public static Respuesta responder(String pregunta) {
        String q = normalizar(pregunta);
        if (q.isEmpty()) {
            return new Respuesta("vacia", "Escribe tu pregunta", "No recibí ninguna pregunta. Escribe con tus palabras qué problema tienes, por ejemplo: «no puedo guardar una nota».", preguntasSugeridas());
        }
        String relleno = " " + q + " ";
        if (q.split(" ").length <= 4 && coincideFrase(relleno, GRACIAS)) {
            return new Respuesta("gracias", "¡Con gusto!", "Me alegra ayudarte. Si tienes otra duda, aquí estoy.", preguntasSugeridas());
        }
        Tema mejor = null;
        int puntos = 0;
        List<Tema> otros = new ArrayList<>();
        for (Tema t : TEMAS) {
            int p = puntuar(t, relleno, q);
            if (p > puntos) {
                if (mejor != null && puntos >= 2) otros.add(mejor);
                mejor = t;
                puntos = p;
            } else if (p >= 2) {
                otros.add(t);
            }
        }
        if (mejor == null || puntos < 2) {
            if (q.split(" ").length <= 3 && coincideFrase(relleno, SALUDOS)) {
                return new Respuesta("saludo", "Hola", presentacion(), preguntasSugeridas());
            }
            return new Respuesta("sin-tema", "No encontré ese tema",
                    "No estoy seguro de haber entendido. Prueba con otras palabras (por ejemplo: «contraseña», «nota», «período», «Aula») o elige una de estas ayudas. "
                            + "Si es un error del sistema, anota el mensaje exacto y la hora y envíaselo al administrador.",
                    preguntasSugeridas());
        }
        List<String> sug = new ArrayList<>();
        for (Tema o : otros) {
            if (sug.size() < 3) sug.add(o.titulo());
        }
        for (String r : mejor.relacionadas()) {
            if (sug.size() < 3 && !sug.contains(r)) sug.add(r);
        }
        return new Respuesta(mejor.id(), mejor.titulo(), mejor.texto(), List.copyOf(sug));
    }

    private static boolean coincideFrase(String relleno, List<String> frases) {
        for (String f : frases) if (relleno.contains(" " + f + " ")) return true;
        return false;
    }

    /** Puntos de un tema: las frases clave completas valen más, y las palabras sueltas cuentan si son específicas. */
    private static int puntuar(Tema t, String relleno, String q) {
        int p = 0;
        if (normalizar(t.titulo()).equals(q)) p += 20;
        Set<String> palabras = new HashSet<>(List.of(q.split(" ")));
        for (String clave : t.claves()) {
            if (clave.contains(" ")) {
                if (relleno.contains(" " + clave + " ")) p += 3 * clave.split(" ").length;
            } else if (clave.length() >= 3 && !RELLENO.contains(clave) && coincidePalabra(palabras, clave)) {
                p += 2;
            }
        }
        return p;
    }

    private static boolean coincidePalabra(Set<String> palabras, String clave) {
        if (palabras.contains(clave)) return true;
        if (clave.length() < 5) return false;
        for (String w : palabras) {
            if (w.length() >= 5 && (w.startsWith(clave) || clave.startsWith(w))) return true;
        }
        return false;
    }
}
