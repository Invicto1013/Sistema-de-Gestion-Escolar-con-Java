# Historial de cambios (change-log)

| Versión | Fecha | Cambios principales |
|---|---|---|
| v1.1.0 | — | Panel principal animado, estaciones del año, modos de visión y accesibilidad. |
| v1.2.0 | — | Mejoras de interfaz y documentación (ver `docs/NOVEDADES_v1.2.0.md`). |
| v1.3.0 | — | Extensiones escolares: anuncios, horarios, conducta, boleta oficial y carnet con QR; seguridad por rol; JaCoCo 0.8.15 (ver `docs/NOVEDADES_v1.3.0.md`). |
| v1.4.0 | 2026-11-13 | Roles director/a y secretario/a; creación de personal por el administrador; avisos por correo (Brevo/SMTP/manual); icono ❓ «Acerca de»; menú de escritorio desplazable; migración a TiDB Cloud. |
| v1.4.1 | 2026-11-29 | Estabilidad y agilidad (10 mejoras, ver `docs/ESTABILIDAD_AGILIDAD.md`); el ejecutable incluye los scripts de base de datos y los aplica solo. |
| v1.4.2 | 2026-11-30 | Entrar a la web con un código QR (`/acceso-qr`, ver `docs/ACCESO_QR.md`). |
| v1.4.3 | 2026-11-30 | Nombre visible «SIGE Education RD» (ventanas, web, boleta, correo, PWA). Códigos técnicos (SIGE-…), paquetes y .jar no cambian. |
| v1.4.4 | 2026-12-01 | Cinco mejoras académicas en Herramientas escolares (71 en total): nota necesaria en el final, cuadro de honor, choque de horarios, situación de promoción y conversión de notas. |
| v1.4.5 | 2026-12-01 | Cinco mejoras para cada rol en Herramientas escolares (96 en total): 25 herramientas nuevas para profesor, estudiante, padre o tutor, director/a y secretario/a (ver `docs/HERRAMIENTAS_ESCOLARES.md`). |
| v1.4.6 | 2026-12-01 | El director ve también las herramientas del profesor y el padre o tutor las del estudiante. |
| v1.5.0 | 2026-12-01 | Versión 1.5.0: contraseñas comunes rechazadas, cabecera de seguridad extra, 5 herramientas generales (101 en total), verificación del ejecutable ampliada y novedades en `docs/NOVEDADES_v1.5.0.md`. |
| v1.5.1 | 2026-12-02 | Cuatro herramientas más (105 en total: reparto en grupos, peso de la mochila, hora de salir de casa, consumo de papel), `/version` y `/robots.txt` en la web. |
| v1.6.0 | 2026-12-02 | Generador de citas bíblicas: mensajes emergentes que desaparecen a los 10 segundos, en la web (`/citas.js`) y en el escritorio. Ver `docs/CITAS_BIBLICAS.md`. |
| Aula v1.1.0 | pendiente de publicar | Dominó para dos jugadores en línea; icono ❓ «Acerca de» (repositorio `sige-aula`). |

Completar las fechas vacías con `git log --date=short --format="%ad %h %s"` y `git tag`.
TiDB no es MySQL al 100 %.

- 2026-11-18: Registro del error real en `saveGrade` (INC-009).
- 2026-11-18: Producción: `sessionVariables=tidb_enable_noop_functions=ON` en `SIGE_DB_URL` (INC-009).
- 2026-11-19: Respaldo: `mysqldump` sin `--single-transaction` (TiDB no admite SAVEPOINT).
- 2026-11-19: Producción: bloqueo de IP de claves API desactivado en Brevo (INC-010).
- 2026-11-19: Nueva función: eliminar usuario (solo ADMIN).
- 2026-11-21: Modelo de evaluación académica: cálculo de índice escolar, condición del alumno y honores (`IndiceAcademico.java`).
- 2026-11-21: Reglas escolares de asistencia: control de derecho a examen ordinario y alertas por inasistencia (`ReglasAsistencia.java`).
- 2026-11-21: Evaluación disciplinaria escolar: ponderación de méritos, faltas y alertas de orientación (`EvaluacionConducta.java`).
- 2026-11-21: Validador de horarios escolares: prevención de choque o cruce de horarios en secciones (`ValidadorHorarios.java`).
- 2026-11-21: Malla curricular: validación de prerrequisitos de asignaturas y límite de carga académica (`ValidadorCurricular.java`).
- 2026-11-21: Identificadores escolares: validación de matrículas, códigos de asignatura y RNE MINERD (`IdentificadorEscolar.java`).
- 2026-11-21: Recuperación académica: cálculo oficial MINERD de pruebas completivas y extraordinarias (`CalculoRecuperacion.java`).
- 2026-11-21: Capacidad escolar: gestión de aforo, disponibilidad de cupos y prevención de sobrecupo (`ValidadorCapacidadSeccion.java`).
- 2026-11-21: Admisión por edad: validación de edad cronológica y detección de sobreedad (`ValidadorEdadEstudiante.java`).
- 2026-11-21: Identidad nacional: validación con algoritmo oficial Módulo 10 de Cédula Dominicana (`ValidadorCedulaDominicana.java`).
- 2026-11-21: Contacto escolar: validación y máscara de teléfonos de emergencia dominicanos 809/829/849 (`ValidadorTelefonoDominicano.java`).
- 2026-11-21: Certificación oficial: validación de Libro, Folio y Acta MINERD para récord de notas (`ValidadorActaCalificaciones.java`).
- 2026-11-21: Correos escolares: validación de dominios educativos y sugerencia de usuarios (`ValidadorCorreoInstitucional.java`).
- 2026-11-21: Registro de centro: validación de código de centro educativo MINERD y distrito escolar (`ValidadorCentroEducativo.java`).
- 2026-11-21: Biblioteca escolar: algoritmo de checksum para ISBN-10 e ISBN-13 en libros de texto (`ValidadorBibliotecaEscolar.java`).
- 2026-11-21: Becas escolares: reglas de asignación por índice académico y descuentos en matrícula (`ValidadorBecaAcademica.java`).
- 2026-11-21: Servicio social escolar: certificación de 60 horas comunitarias obligatorias MINERD (`ControlServicioSocial.java`).
- 2026-11-21: Emergencias médicas: validación de 911, contactos y grupos sanguíneos en fichas (`ValidadorEmergenciaMedica.java`).
- 2026-11-21: Salud escolar: validación de exequátur médico y esquema de vacunación estudiantil (`ValidadorCertificadoSaludEscolar.java`).
- 2026-11-21: Registro civil escolar: validación de actas de nacimiento JCE para admisión (`ValidadorActaNacimientoEscolar.java`).
- 2026-11-21: Identidad y diferenciación de producto: adopción del Código Único de Estudiante autónomo (CUE `SIGE-YYYY-XXXXX`), actas y suficiencia académica propia (`docs/IDENTIDAD_Y_DIFERENCIACION_SIGE.md`).
- 2026-11-23: Verificación documental: códigos de integridad `DOC-XXXX-XXXX-XXXX` y URLs institucionales (`ValidadorFirmaDigitalDocumento.java`).
- 2026-11-23: Gestión de profesorado: cálculo y prevención de sobrecarga docente y límites de secciones (`CalculadorCargaDocente.java`).
- 2026-11-23: Bienestar escolar: validación reglamentaria de excusas y reprogramación de exámenes (`ValidadorExcusaEscolar.java`).
- 2026-11-23: Analítica de retención: índice predictivo de riesgo de deserción y abandono escolar (`CalculadorRiesgoDesercion.java`).
- 2026-11-23: Credenciales QR: carnets estudiantiles inteligentes con payload de seguridad (`ValidadorCarnetInteligente.java`).
- 2026-11-23: Finanzas escolares: cálculo de mensualidades, descuentos familiares y control de mora (`CalculadorFinanzasEscolares.java`).
- 2026-11-23: Traslados de alumnos: gestión de transferencias escolares y paz y salvo financiero (`ValidadorTransferenciaEscolar.java`).
- 2026-11-23: Formación integral: inscripción y límites de clubes extracurriculares (`ValidadorClubExtracurricular.java`).
- 2026-11-23: Transporte escolar: asignación y validación de rutas y paradas escolares (`ValidadorTransporteEscolar.java`).
- 2026-11-23: Comedor escolar: gestión de planes nutricionales y prevención de alérgenos (`ValidadorComedorEscolar.java`).
- 2026-11-23: Préstamo de tecnología: control de tablets, laptops y mora en devoluciones (`ValidadorPrestamoDispositivo.java`).
- 2026-11-23: Calidad docente: evaluación multidimensional del profesorado (`CalculadorEvaluacionDocente.java`).
- 2026-11-23: Infraestructura: casilleros estudiantiles con nomenclatura por pabellón (`ValidadorCasilleroEscolar.java`).
- 2026-11-23: Democracia escolar: sistema de votación para el consejo estudiantil (`ValidadorVotoEstudiantil.java`).
- 2026-11-23: Seguridad de salida: entrega de alumnos mediante PIN de terceros autorizados (`ValidadorRetiroEstudiante.java`).
- 2026-11-23: Idoneidad académica: validación de títulos universitarios de educadores (`ValidadorTituloDocente.java`).
- 2026-11-23: Salas de cómputo: inventario y validación de MAC en laboratorios STEM (`ValidadorLaboratorioInformatica.java`).
- 2026-11-23: Diagnóstico pedagógico: pruebas de entrada y refuerzo académico (`CalculadorPruebaDiagnostica.java`).
- 2026-11-23: Admisión escolar: control y completitud de expedientes de nuevo ingreso (`ValidadorAdmisionNuevoIngreso.java`).
- 2026-11-23: Feria científica: baremos de evaluación de proyectos y prototipos (`CalculadorFeriaCientifica.java`).
- 2026-11-23: Banco de libros: control de préstamos, conservación física y reposición (`GestorBancoLibrosTexto.java`).
- 2026-11-23: Familia y escuela: citaciones formales a tutores por la dirección (`ValidadorCitacionPadres.java`).
- 2026-11-23: Salidas escolares: validación de seguro y autorizaciones de excursiones (`ValidadorExcursionEscolar.java`).
- 2026-11-23: Deporte escolar: baremos de rendimiento y aptitud física (`CalculadorAptitudFisica.java`).
- 2026-11-23: Salud escolar: historial de enfermería y primeros auxilios (`ValidadorEnfermeriaEscolar.java`).
- 2026-11-23: Divulgación estudiantil: gestión del periódico y publicaciones escolares (`GestorPublicacionEscolar.java`).
- 2026-11-23: Escuela de padres: seguimiento de asistencia a talleres familiares (`GestorEscuelaParaPadres.java`).
- 2026-11-23: Comunidad Alumni: registro y seguimiento a egresados de bachillerato (`ValidadorRedEgresados.java`).
- 2026-11-23: Calendario académico: gestión de eventos, feriados y días hábiles (`GestorCalendarioAcademico.java`).
- 2026-11-23: Refuerzo académico: validación de planes y cálculo de mejora (`ValidadorPlanRefuerzoAcademico.java`).
- 2026-11-23: Estadísticas grupales: media, mediana, aprobación y rangos por sección (`CalculadorPromedioGrupal.java`).
- 2026-11-23: Consejo docente: convocatoria, quórum, resoluciones y actas (`GestorReunionConsejo.java`).
- 2026-11-23: Permanencia extendida: permisos horarios fuera de jornada regular (`ValidadorPermisoPermanencia.java`).
- 2026-11-23: Créditos académicos: acumulación y elegibilidad de graduación (`CalculadorCreditosAcademicos.java`).
- 2026-11-23: Inventario escolar: control de bienes, valoración y deterioro (`GestorInventarioEscolar.java`).
- 2026-11-23: Proyecto integrador: rúbrica ponderada y validación de equipos (`ValidadorProyectoIntegrador.java`).
- 2026-11-23: Mejoras del protocolo de pruebas: perfil Maven `integration` + MySQL desechable (`deploy/db-test/`), umbral de cobertura en CI (`verificar-umbral.sh`, paquete `com.unev.sige.model`) y contratos de cabeceras/cookie (`SeguridadWeb`, `SeguridadWebTest`, `ContratosHttpTest`).
- 2026-11-23: Herramientas escolares: las 36 reglas del paquete `model` quedan visibles por rol en la web (`/herramientas`) y en el escritorio (menú «Herramientas»), sin guardar datos (`CatalogoHerramientas`, `HerramientasWeb`, `HerramientasPanel`). Corrige además la detección de alérgenos compuestos del comedor.
- 2026-11-24: Registros de herramientas escolares: tablas `herramienta_registros` y `herramienta_registro_datos` (`sql/fase_herramientas_escolares.sql`), botón «Calcular y guardar», «Mis registros» y descarga en PDF (uno o el listado) en web y escritorio; los campos sensibles no se guardan, límite de 200 por usuario y borrado de registros al eliminar la cuenta.
- 2026-11-24: Herramientas escolares: submenú plegable por grupos, orden, iconos, diseño y animaciones (web y escritorio).
- 2026-11-24: Iconos en el menú web para Herramientas (🧰), Mis registros (💾) y Reporte (📑).
- 2026-11-24: Planes de servicio (Esencial/Estándar/Institucional): tabla suscripcion_centro, web /planes y panel de escritorio, solo ADMIN cambia.
- 2026-11-24: Carnet de identidad del personal (profesor, director/a, secretario/a): web /carnet-personal y /personal-carnets, panel de escritorio, color por rol, plantilla compartida con el carnet estudiantil (ver docs/CARNET_PERSONAL.md).
- 2026-11-24: Ejecutable sin credenciales: asistente de primer arranque, configuración por equipo en %APPDATA%\SIGE, empaquetar.bat ya no copia config.properties (ver docs/EJECUTABLE_PRIMER_ARRANQUE.md).
- 2026-11-28: Infraestructura escolar: validación de órdenes de mantenimiento `MNT-YYYY-XXXX` (`ValidadorMantenimientoInfraestructura.java`).
- 2026-11-28: Presupuesto departamental: control de ejecución, alerta al 85% y sobregiro (`CalculadorPresupuestoDepartamento.java`).
- 2026-11-28: Tutoría entre pares: validación de mentores estudiantiles y cupos (`ValidadorTutoriaPares.java`).
- 2026-11-28: Eventos culturales: gestión de actos cívicos, festivales y aforo (`GestorEventoCultural.java`).
- 2026-11-28: Seguro escolar: validación de vigencia y cobertura mínima de pólizas (`ValidadorSeguroEscolar.java`).
- 2026-11-28: Puntualidad docente: cálculo de incentivos por asistencia perfecta (`CalculadorBonoPuntualidadDocente.java`).
- 2026-11-28: Auditoría de expedientes: verificación de documentos requeridos y cumplimiento (`ValidadorAuditoriaExpediente.java`).
- 2026-11-28: Reserva de laboratorios: prevención de conflictos horarios y control de aforo (`GestorReservaLaboratorio.java`).
- 2026-11-28: Pasantías técnicas: validación de convenios empresariales y seguro activo (`ValidadorConvenioPasantia.java`).
- 2026-11-28: Convivencia escolar: cálculo de índice disciplinario semestral y estatus (`CalculadorIndiceDisciplinario.java`).
- 2026-11-28: Olimpiadas académicas: validación de inscripciones `OLI-YYYY-XXXX` (`ValidadorOlimpiadaAcademica.java`).
- 2026-11-28: Asistencia docente: cálculo de porcentaje mensual y alertas (`CalculadorAsistenciaDocente.java`).
- 2026-11-28: Salidas anticipadas: permisos `SAL-YYYY-XXXX` con autorización familiar (`ValidadorPermisoSalidaAnticipada.java`).
- 2026-11-28: Descuentos familiares: combinación de beca académica y hermanos (`CalculadorDescuentoBecaFamiliar.java`).
- 2026-11-28: Extensión docente: acreditación de servicio comunitario `EXT-YYYY-XXXX` (`ValidadorServicioComunitarioDocente.java`).
- 2026-11-28: Aula audiovisual: gestión de reservas `AUDV-YYYY-XXXX` (`GestorPrestamoAulaAudiovisual.java`).
- 2026-11-28: Encuesta familiar: evaluación de satisfacción de padres `ENC-YYYY-XXXX` (`ValidadorEncuestaSatisfaccionFamiliar.java`).
- 2026-11-28: Fomento lector: cálculo de meta anual de lectura escolar (`CalculadorMetaLecturaEscolar.java`).
- 2026-11-28: Certificados: validación `CERT-YYYY-XXXX` de participación en eventos (`ValidadorCertificadoParticipacion.java`).
- 2026-11-28: Seguridad escolar: evaluación de protocolos de simulacro `SIM-YYYY-XXXX` (`ValidadorProtocoloSimulacro.java`).
- 2026-11-28: Catálogo por roles: vinculación de las 20 mejoras recientes a `ADMIN`, `DIRECTOR`, `SECRETARIA`, `PROFESOR`, `ESTUDIANTE` y `PADRE` en `CatalogoHerramientas` (56 herramientas) e `IconosHerramientas`.
- 2026-11-28: Catálogo ampliado a 66 herramientas: se vinculan por rol 10 reglas que no tenían entrada (asistencia semestral, nivelación, planificación semanal, capacitación docente, horas de suplencia, índice nutricional, control de visitantes, protocolo de convivencia, cambio de sección y tasa de promoción), con pruebas unitarias propias (`CatalogoHerramientas`, `IconosHerramientas`).
- 2026-12-02: Autorización de imagen: validación de consentimientos `IMG-YYYY-XXXX` (`ValidadorAutorizacionImagen.java`).
- 2026-12-02: Caja chica escolar: control de comprobantes y reposición `CAJA-` (`CalculadorFondoCajaChica.java`).
- 2026-12-02: Donaciones institucionales: validación `DON-YYYY-XXXX` y actas (`ValidadorDonacionInstitucional.java`).
- 2026-12-02: Mora anual: recargo progresivo por tramos de 15 días (`CalculadorMoraMatriculaAnual.java`).
- 2026-12-02: Proveedores escolares: vigencia de contratos `PROV-YYYY-XXXX` (`ValidadorContratoProveedorEscolar.java`).
- 2026-12-02: Voluntariado familiar: inscripción en brigadas `VOL-YYYY-XXXX` (`ValidadorVoluntariadoFamiliar.java`).
- 2026-12-02: Asamblea de padres: quórum y votación `ASAM-YYYY-XXXX` (`GestorAsambleaGeneralPadres.java`).
- 2026-12-02: Beca deportiva y cultural: postulaciones `BDC-YYYY-XXXX` (`ValidadorBecaDeportivaCultural.java`).
- 2026-12-02: Constancias de estudio: validación `CONST-YYYY-XXXXX` (`ValidadorCodigoConstanciaEstudio.java`).
- 2026-12-02: Sellos digitales: generación y validación `SELLO-XXXX-XXXX` (`ValidadorSelloDigitalBoleta.java`).
- 2026-12-02: Catálogo ampliado a 76 herramientas: vinculación por rol de las 10 nuevas mejoras en `CatalogoHerramientas` e `IconosHerramientas`.
- 2026-12-02: Limpieza de advertencias: eliminadas importaciones sin uso y reemplazo de importaciones comodín por explícitas en modelos y pruebas JUnit.
- 2026-12-02: Homologación de asignaturas: validación `HOM-YYYY-XXXX` (`ValidadorHomologacionAsignatura.java`).
- 2026-12-02: Ponderación trimestral: cálculo ponderado 30/35/35 (`CalculadorPonderacionTrimestral.java`).
- 2026-12-02: Exoneración de examen final: elegibilidad `EXO-YYYY-XXXX` (`ValidadorExoneracionExamenFinal.java`).
- 2026-12-02: Club de lectura escolar: control de cupo `CLB-YYYY-XXXX` (`GestorClubLecturaEscolar.java`).
- 2026-12-02: Permiso de ausencia docente: licencias `PAD-YYYY-XXXX` con suplente (`ValidadorPermisoAusenciaDocente.java`).
- 2026-12-02: Evaluación entre pares docentes: promedio de 4 criterios (`CalculadorEvaluacionParesDocente.java`).
- 2026-12-02: Publicación académica docente: material `PUBD-YYYY-XXXX` (`ValidadorPublicacionAcademicaDocente.java`).
- 2026-12-02: Botiquín de aula: inspección de vigencia e insumos `BOT-YYYY-XXXX` (`ValidadorBotiquinAula.java`).
- 2026-12-02: Alergias médicas: alertas a medicamentos `MED-YYYY-XXXX` (`ValidadorAlergiaMedicamento.java`).
- 2026-12-02: Transporte seguro: checklist de unidad `TRN-YYYY-XXXX` (`GestorProtocoloTransporteSeguro.java`).
- 2026-12-02: Dieta especial: solicitudes médicas en comedor `DIE-YYYY-XXXX` (`ValidadorDietaEspecialComedor.java`).
- 2026-12-02: Depreciación de equipos: cálculo lineal anual (`CalculadorDepreciacionEquipoEscolar.java`).
- 2026-12-02: Orden de compra escolar: cotizaciones comparativas `OC-YYYY-XXXX` (`ValidadorOrdenCompraEscolar.java`).
- 2026-12-02: Viáticos docentes: cálculo por excursión (`CalculadorViaticoExcursionDocente.java`).
- 2026-12-02: Salón de actos: reservas por aforo `SALON-YYYY-XXXX` (`ValidadorReservaSalonActos.java`).
- 2026-12-02: Buzón familiar: sugerencias categorizadas `SUG-YYYY-XXXX` (`ValidadorBuzonSugerenciasFamiliar.java`).
- 2026-12-02: Escuela de verano familiar: talleres `VER-YYYY-XXXX` (`GestorEscuelaVeranoFamiliar.java`).
- 2026-12-02: Reconocimiento familiar: nominaciones `REC-YYYY-XXXX` (`ValidadorReconocimientoFamiliar.java`).
- 2026-12-02: Expediente digital: validación `EXP-YYYY-XXXXX` (`ValidadorCodigoExpedienteDigital.java`).
- 2026-12-02: Diploma de graduación: validación `DIP-YYYY-XXXXX` (`ValidadorCodigoDiplomaGraduacion.java`).
- 2026-12-02: Catálogo ampliado a 96 herramientas: vinculación por rol de las 20 nuevas mejoras en `CatalogoHerramientas` e `IconosHerramientas`.
- 2026-12-02: Recursos didácticos digitales: validación `DID-YYYY-XXXX` (`ValidadorRecursoDidactico.java`).
- 2026-12-02: Promedio ponderado por créditos: clasificación de rendimiento (`CalculadorPromedioPonderadoCreditos.java`).
- 2026-12-02: Tutoría individual docente: agenda `TIND-YYYY-XXXX` (`ValidadorTutoriaIndividualDocente.java`).
- 2026-12-02: Antigüedad docente: bonificación escalonada por años de servicio (`CalculadorAntiguedadDocente.java`).
- 2026-12-02: Evacuación por aula: bitácora de simulacros `EVAC-YYYY-XXXX` (`ValidadorSimulacroEvacuacionAula.java`).
- 2026-12-02: Control térmico de comedor: rangos seguros `TEMP-YYYY-XXXX` (`ValidadorControlTemperaturaComedor.java`).
- 2026-12-02: Costo de excursión: prorrateo por alumno (`CalculadorCostoExcursionPorAlumno.java`).
- 2026-12-02: Baja de mobiliario: actas de descargo `BAJA-YYYY-XXXX` (`ValidadorBajaMobiliarioEscolar.java`).
- 2026-12-02: Comité de padres: directiva de curso `CPC-YYYY-XXXX` (`ValidadorComitePadresCurso.java`).
- 2026-12-02: Solicitud de transcript: validación `TRNS-YYYY-XXXXX` (`ValidadorCodigoSolicitudTranscript.java`).
- 2026-12-02: Catálogo ampliado a 106 herramientas: vinculación por rol de las 10 nuevas mejoras en `CatalogoHerramientas` e `IconosHerramientas`.
| v1.7.0 | 2026-12-03 | Asistente virtual de ayuda (web y escritorio, sin servicios externos, ver `docs/ASISTENTE_VIRTUAL.md`); catálogo de citas bíblicas ampliado de 16 a 126; incluye las 40 herramientas escolares nuevas del PR #39 (145 en total). |
| v1.7.1 | 2026-12-03 | Login rediseñado (tarjeta única, botones de QR y registro, mostrar contraseña); barra superior plegable abierta por el logo; corregido «El campo id es demasiado largo» en herramientas con identificador largo; sin desbordamiento horizontal en móvil. |
| v1.7.2 | 2026-12-04 | Corregido el desplegable «Modo de visión» del menú plegable (login y móvil), que se abría fuera de la pantalla y tapaba el formulario. |
| v1.7.3 | 2026-12-04 | Corregido el panel del rol padre/tutor, que fallaba por una consulta SQL con las cláusulas pegadas; prueba para todos los roles. |
| v1.8.0 | 2026-12-09 | Catálogo de centros educativos (escuelas, liceos y politécnicos) con «Centro principal» por defecto, asignación de personas y auditoría; solo ADMIN y DIRECTOR (ver `docs/CATALOGO_CENTROS.md`). |
| v1.8.1 | 2026-12-10 | El catálogo de centros educativos también está en el ejecutable de escritorio (menú «Centros educativos» para administración y dirección). |
| v1.9.0 | 2026-12-10 | Aviso de actualización en el ejecutable: detecta en GitHub una versión más nueva y ofrece descargarla, ver novedades u omitirla (ver `docs/ACTUALIZACIONES.md`). |
| v1.10.0 | 2026-12-13 | Planes a US$ 30 / 70 / 100 al mes y modo sin internet con base local en el ejecutable (ver `docs/MODO_SIN_INTERNET.md`). |
| v1.11.0 | 2026-12-14 | Pago del plan con PayPal (1 o 12 meses), con comprobación de orden, monto y persona; historial y «Pagado hasta» (ver `docs/PAGOS.md`). |
| v1.11.1 | 2026-12-14 | Aviso de vencimiento del plan pagado (7 días antes y vencido) en el inicio y en Planes, solo informativo (ver `docs/PAGOS.md`). |
| v1.12.0 | 2026-12-14 | Sincronización del modo sin internet: descargar datos de la nube y enviar asistencias y notas con detección de conflictos y período cerrado (ver `docs/MODO_SIN_INTERNET.md`). |
| v1.13.0 | 2026-12-14 | Separación de datos por centro, etapa 1: usuarios, solicitudes, profesores, estudiantes, vínculos, secciones, reporte de inscripciones y boletas; ADMIN ve todos los centros (ver `docs/SEPARACION_POR_CENTRO.md`). |
| v1.14.0 | 2026-12-14 | Separación de datos por centro, etapa 2: asistencia, conducta, auditoría, indicadores del panel y protección de escrituras (inscribir, conducta, horarios). |
| v1.14.1 | 2026-12-14 | Separación por centro, etapa 3: anuncios y calificaciones filtrados por centro; guardado de notas protegido. |\n