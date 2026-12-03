package com.unev.sige.model;

import java.util.Map;

/** Icono (emoji) de cada herramienta y de cada grupo, y el color de acento de cada grupo. Compartido por web y escritorio. */
public final class IconosHerramientas {

    private static final Map<String, String> POR_HERRAMIENTA = Map.ofEntries(
            Map.entry("aptitud-fisica", "🏃"), Map.entry("promedio-grupal", "📊"), Map.entry("prueba-diagnostica", "🧪"),
            Map.entry("riesgo-desercion", "⚠️"), Map.entry("creditos", "🎓"), Map.entry("proyecto-integrador", "🧩"),
            Map.entry("plan-refuerzo", "🛟"), Map.entry("feria-cientifica", "🔬"), Map.entry("calendario", "📅"),
            Map.entry("carga-docente", "⚖️"), Map.entry("evaluacion-docente", "⭐"), Map.entry("titulo-docente", "📜"),
            Map.entry("reunion-consejo", "🏛️"), Map.entry("excusa", "🩺"), Map.entry("comedor", "🍽️"),
            Map.entry("retiro-estudiante", "🚪"), Map.entry("permiso-permanencia", "⏰"), Map.entry("transporte", "🚌"),
            Map.entry("enfermeria-codigo", "🏥"), Map.entry("excursion-codigo", "🧭"), Map.entry("citacion-codigo", "📨"),
            Map.entry("finanzas", "💰"), Map.entry("inventario", "📦"), Map.entry("banco-libros", "📚"),
            Map.entry("prestamo-dispositivo", "💻"), Map.entry("transferencia", "🔄"), Map.entry("admision-codigo", "📝"),
            Map.entry("escuela-padres", "👪"), Map.entry("club", "⚽"), Map.entry("voto-estudiantil", "🗳️"),
            Map.entry("egresado-codigo", "🎖️"), Map.entry("publicacion-codigo", "📰"), Map.entry("carnet", "🪪"),
            Map.entry("casillero", "🔐"), Map.entry("firma-digital", "✍️"), Map.entry("laboratorio-mac", "🖥️"),
            Map.entry("tutoria-pares", "🤝"), Map.entry("reserva-laboratorio", "⚗️"), Map.entry("convenio-pasantia", "🏢"),
            Map.entry("olimpiada-academica", "🏅"), Map.entry("meta-lectura", "📖"), Map.entry("bono-puntualidad", "⏱️"),
            Map.entry("asistencia-docente", "📋"), Map.entry("servicio-comunitario-docente", "🤲"), Map.entry("seguro-escolar", "🛡️"),
            Map.entry("indice-disciplinario", "⚖️"), Map.entry("salida-anticipada", "🚶"), Map.entry("protocolo-simulacro", "🚨"),
            Map.entry("mantenimiento-infraestructura", "🔧"), Map.entry("presupuesto-departamento", "💵"), Map.entry("auditoria-expediente", "📁"),
            Map.entry("descuento-beca-familiar", "🏷️"), Map.entry("aula-audiovisual", "📽️"), Map.entry("evento-cultural", "🎭"),
            Map.entry("encuesta-familiar", "🗳️"), Map.entry("certificado-participacion", "📜"),
            Map.entry("indice-asistencia-semestral", "📆"), Map.entry("inscripcion-nivelacion", "🧩"), Map.entry("planificacion-semanal", "🗒️"),
            Map.entry("capacitacion-docente", "🎓"), Map.entry("horas-suplencia", "🕒"), Map.entry("indice-nutricional", "🍎"),
            Map.entry("control-visitantes", "🪪"), Map.entry("protocolo-acoso", "🤝"), Map.entry("cambio-seccion", "🔀"),
            Map.entry("tasa-promocion", "📈"), Map.entry("nota-necesaria", "🎯"), Map.entry("cuadro-honor", "🏆"),
            Map.entry("choque-horarios", "⚡"), Map.entry("promocion-estudiante", "🎒"), Map.entry("conversion-notas", "🔢"),
            Map.entry("ritmo-correccion", "✏️"), Map.entry("distribucion-notas", "📊"), Map.entry("ajuste-notas", "➕"),
            Map.entry("reparto-clase", "⏳"), Map.entry("nota-ponderada", "⚖️"),
            Map.entry("plan-estudio", "📚"), Map.entry("cuenta-regresiva", "⏰"), Map.entry("faltas-permitidas", "🚫"),
            Map.entry("meta-promedio", "🚀"), Map.entry("sesiones-estudio", "🍅"),
            Map.entry("presupuesto-familiar", "👨‍👩‍👧"), Map.entry("calendario-cuotas", "🗓️"), Map.entry("ahorro-utiles", "🐷"),
            Map.entry("sueno-escolar", "😴"), Map.entry("tiempo-tareas", "📝"),
            Map.entry("ocupacion-aulas", "🏫"), Map.entry("relacion-estudiantes-docente", "👥"), Map.entry("punto-equilibrio", "⚖️"),
            Map.entry("dias-lectivos", "📅"), Map.entry("cobertura-horas", "🧮"),
            Map.entry("espera-fila", "🧍"), Map.entry("expediente-completo", "🗃️"), Map.entry("agenda-citas", "📒"),
            Map.entry("cuadre-caja", "💰"), Map.entry("vencimientos", "⌛"),
            Map.entry("simulacro-evacuacion", "🏃"), Map.entry("control-botiquin", "🩹"), Map.entry("supervision-excursion", "🚌"),
            Map.entry("monto-en-letras", "🧾"), Map.entry("dias-habiles", "🗓️"),
            Map.entry("reparto-grupos", "🧑‍🤝‍🧑"), Map.entry("peso-mochila", "🎒"), Map.entry("tiempo-traslado", "🚏"), Map.entry("consumo-papel", "📄"),
            Map.entry("autorizacion-imagen", "📷"), Map.entry("fondo-caja-chica", "🪙"),
            Map.entry("donacion-institucional", "🎁"), Map.entry("mora-matricula", "💳"), Map.entry("contrato-proveedor", "📑"),
            Map.entry("voluntariado-familiar", "🙋"), Map.entry("asamblea-padres", "🏛️"), Map.entry("beca-deportiva-cultural", "🏆"),
            Map.entry("constancia-estudio", "📄"), Map.entry("sello-digital-boleta", "🔏"),
            Map.entry("homologacion-asignatura", "🔁"), Map.entry("ponderacion-trimestral", "🧮"), Map.entry("exoneracion-examen", "🌟"),
            Map.entry("club-lectura", "📚"), Map.entry("permiso-ausencia-docente", "🗓️"), Map.entry("evaluacion-pares-docente", "👥"),
            Map.entry("publicacion-academica-docente", "📝"), Map.entry("botiquin-aula", "🩹"), Map.entry("alergia-medicamento", "💊"),
            Map.entry("transporte-seguro", "🛡️"), Map.entry("dieta-especial-comedor", "🥗"), Map.entry("depreciacion-equipo", "📉"),
            Map.entry("orden-compra-escolar", "🧾"), Map.entry("viatico-excursion-docente", "🧳"), Map.entry("reserva-salon-actos", "🎤"),
            Map.entry("buzon-sugerencias-familiar", "💬"), Map.entry("escuela-verano-familiar", "☀️"), Map.entry("reconocimiento-familiar", "🎗️"),
            Map.entry("codigo-expediente-digital", "🗂️"), Map.entry("codigo-diploma-graduacion", "🎓"),
            Map.entry("recurso-didactico", "🎞️"), Map.entry("promedio-ponderado-creditos", "📐"),
            Map.entry("tutoria-individual-docente", "🧑‍🏫"), Map.entry("antiguedad-docente", "🕰️"),
            Map.entry("simulacro-evacuacion-aula", "🚪"), Map.entry("temperatura-comedor", "🌡️"),
            Map.entry("costo-excursion-alumno", "🚌"), Map.entry("baja-mobiliario", "🗑️"),
            Map.entry("comite-padres-curso", "👨‍👩‍👧"), Map.entry("solicitud-transcript", "📑"));

    private static final Map<String, String> ICONO_GRUPO = Map.of(
            "Académico", "📘", "Docentes", "👩‍🏫", "Bienestar y seguridad", "🛡️",
            "Administración", "🗂️", "Familia y comunidad", "🏡", "Documentos y códigos", "🔖");

    private static final Map<String, String> ACENTO_GRUPO = Map.of(
            "Académico", "#2563eb", "Docentes", "#7c3aed", "Bienestar y seguridad", "#e11d48",
            "Administración", "#d97706", "Familia y comunidad", "#0f766e", "Documentos y códigos", "#475569");

    private IconosHerramientas() { }

    public static String icono(String idHerramienta) {
        return POR_HERRAMIENTA.getOrDefault(idHerramienta, "🧰");
    }

    public static String iconoGrupo(String grupo) {
        return ICONO_GRUPO.getOrDefault(grupo, "🧰");
    }

    /** Color hexadecimal (#RRGGBB) del grupo. */
    public static String acento(String grupo) {
        return ACENTO_GRUPO.getOrDefault(grupo, "#0f766e");
    }
}
