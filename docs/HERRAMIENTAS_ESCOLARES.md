# Herramientas escolares

Módulo que hace visibles, según el rol, las reglas escolares del paquete `com.unev.sige.model` (calculadoras y validadores). Está disponible en la **web** (`/herramientas`) y en el **escritorio** (opción «Herramientas» del menú lateral).

## Qué hace y qué no hace
- Cada herramienta tiene un formulario con valores de ejemplo y muestra el resultado de la regla.
- «Calcular» solo consulta. **«Calcular y guardar»** guarda el cálculo (datos ingresados y resultado) para verlo después y descargarlo en PDF; ver «Registros guardados».
- El administrador ve todas; los demás roles ven solo las de la tabla.
- Si un dato no se puede interpretar (número, fecha, formato), se muestra un mensaje en lugar de un error.
- Web y escritorio comparten el mismo catálogo (`CatalogoHerramientas`), así que no pueden diferir.

## Herramientas por rol
| Herramienta | Grupo | Director/a | Secretario/a | Profesor | Estudiante | Padre / Tutor |
|---|---|:-:|:-:|:-:|:-:|:-:|
| Aptitud física | Académico | ✓ |  | ✓ |  |  |
| Asistencia semestral | Académico | ✓ |  | ✓ | ✓ | ✓ |
| Choque de horarios | Académico | ✓ | ✓ | ✓ |  |  |
| Conversión de notas | Académico | ✓ | ✓ | ✓ | ✓ | ✓ |
| Cuadro de honor | Académico | ✓ | ✓ | ✓ |  |  |
| Nota necesaria en el examen final | Académico | ✓ |  | ✓ | ✓ | ✓ |
| Situación de promoción | Académico | ✓ | ✓ | ✓ |  |  |
| Convenio de pasantía | Académico | ✓ | ✓ | ✓ | ✓ |  |
| Créditos académicos | Académico | ✓ | ✓ |  | ✓ |  |
| Días hábiles del calendario | Académico | ✓ | ✓ | ✓ | ✓ | ✓ |
| Estadísticas de un grupo | Académico | ✓ |  | ✓ |  |  |
| Feria científica | Académico | ✓ |  | ✓ |  |  |
| Inscripción a nivelación | Académico | ✓ | ✓ | ✓ | ✓ | ✓ |
| Meta anual de lectura | Académico |  |  | ✓ | ✓ | ✓ |
| Olimpiada académica | Académico | ✓ |  | ✓ | ✓ |  |
| Plan de refuerzo académico | Académico | ✓ |  | ✓ | ✓ |  |
| Proyecto integrador | Académico | ✓ |  | ✓ | ✓ |  |
| Prueba diagnóstica | Académico | ✓ |  | ✓ |  |  |
| Reserva de laboratorio | Académico | ✓ | ✓ | ✓ |  |  |
| Riesgo de deserción | Académico | ✓ |  | ✓ |  |  |
| Tutoría entre pares | Académico | ✓ |  | ✓ | ✓ |  |
| Asistencia mensual docente | Docentes | ✓ | ✓ |  |  |  |
| Bono de puntualidad docente | Docentes | ✓ | ✓ |  |  |  |
| Capacitación docente | Docentes | ✓ |  | ✓ |  |  |
| Carga docente | Docentes | ✓ | ✓ |  |  |  |
| Evaluación docente | Docentes | ✓ |  |  |  |  |
| Extensión docente | Docentes | ✓ |  | ✓ |  |  |
| Horas de suplencia | Docentes | ✓ | ✓ |  |  |  |
| Planificación semanal | Docentes | ✓ |  | ✓ |  |  |
| Reunión de consejo | Docentes | ✓ | ✓ | ✓ |  |  |
| Título del docente | Docentes | ✓ | ✓ |  |  |  |
| Comedor y alérgenos | Bienestar y seguridad |  | ✓ |  | ✓ | ✓ |
| Control de visitantes | Bienestar y seguridad | ✓ | ✓ |  |  |  |
| Código de atención de enfermería | Bienestar y seguridad | ✓ | ✓ | ✓ |  |  |
| Código de citación a padres | Bienestar y seguridad | ✓ | ✓ |  |  |  |
| Código de excursión | Bienestar y seguridad | ✓ | ✓ | ✓ |  |  |
| Excusa de inasistencia | Bienestar y seguridad | ✓ | ✓ |  | ✓ | ✓ |
| Permiso de permanencia | Bienestar y seguridad | ✓ | ✓ | ✓ |  | ✓ |
| Protocolo de convivencia | Bienestar y seguridad | ✓ | ✓ | ✓ |  |  |
| Protocolo de simulacro | Bienestar y seguridad | ✓ | ✓ | ✓ |  |  |
| Retiro de estudiante | Bienestar y seguridad | ✓ | ✓ |  |  | ✓ |
| Salida anticipada | Bienestar y seguridad | ✓ | ✓ | ✓ |  | ✓ |
| Seguro escolar | Bienestar y seguridad | ✓ | ✓ |  |  | ✓ |
| Transporte escolar | Bienestar y seguridad | ✓ | ✓ |  |  | ✓ |
| Índice disciplinario | Bienestar y seguridad | ✓ |  | ✓ | ✓ | ✓ |
| Índice nutricional | Bienestar y seguridad | ✓ | ✓ |  |  | ✓ |
| Auditoría de expediente | Administración | ✓ | ✓ |  |  |  |
| Banco de libros | Administración |  | ✓ | ✓ |  |  |
| Cambio de sección | Administración | ✓ | ✓ |  |  | ✓ |
| Código de solicitud de admisión | Administración | ✓ | ✓ |  |  |  |
| Descuento beca y hermanos | Administración | ✓ | ✓ |  |  | ✓ |
| Inventario escolar | Administración | ✓ | ✓ |  |  |  |
| Mantenimiento de infraestructura | Administración | ✓ | ✓ |  |  |  |
| Mensualidad y mora | Administración | ✓ | ✓ |  |  | ✓ |
| Presupuesto por departamento | Administración | ✓ | ✓ |  |  |  |
| Préstamo aula audiovisual | Administración | ✓ | ✓ | ✓ |  |  |
| Préstamo de dispositivos | Administración |  | ✓ | ✓ | ✓ |  |
| Tasa de promoción | Administración | ✓ | ✓ |  |  |  |
| Transferencia escolar | Administración | ✓ | ✓ |  |  | ✓ |
| Clubes extracurriculares | Familia y comunidad |  |  | ✓ | ✓ | ✓ |
| Código de egresado | Familia y comunidad | ✓ | ✓ |  |  |  |
| Código de publicación estudiantil | Familia y comunidad |  | ✓ | ✓ | ✓ |  |
| Encuesta de satisfacción | Familia y comunidad | ✓ | ✓ |  |  | ✓ |
| Escuela de padres | Familia y comunidad | ✓ | ✓ |  |  | ✓ |
| Evento cultural | Familia y comunidad | ✓ | ✓ | ✓ | ✓ | ✓ |
| Voto estudiantil | Familia y comunidad | ✓ |  | ✓ | ✓ |  |
| Carnet digital con QR | Documentos y códigos | ✓ | ✓ |  | ✓ | ✓ |
| Casillero escolar | Documentos y códigos |  | ✓ |  | ✓ |  |
| Certificado de participación | Documentos y códigos | ✓ | ✓ |  | ✓ |  |
| Documento certificado | Documentos y códigos | ✓ | ✓ |  |  |  |
| Equipo de laboratorio (MAC) | Documentos y códigos | ✓ |  | ✓ |  |  |

## Notas
- Código: `HerramientaEscolar` (modelo del formulario), `CatalogoHerramientas` (las 145 entradas), `HerramientasWeb` (HTML) y `HerramientasPanel` (JavaFX).
- Pruebas: `CatalogoHerramientasTest`, `HerramientasWebTest` y `ContratosHttpTest` (la web exige sesión).
- Para agregar una herramienta: crear la regla en `model`, añadir una entrada en `CatalogoHerramientas` con sus roles y una prueba.
- Las reglas son de apoyo. No sustituyen los reglamentos oficiales ni son expedientes: el PDF indica «solo consulta, sin valor oficial».

## Mejoras académicas añadidas (5)
- **Nota necesaria en el examen final:** con los pesos de la escala (30 % + 30 % + 40 %) y la nota mínima de 70, dice cuánto hay que sacar en el final o si ya no alcanza.
- **Cuadro de honor:** ordena por promedio a quienes cumplen el mínimo y las faltas de conducta permitidas; los empates comparten puesto. Los nombres escritos **no se guardan** en los registros.
- **Choque de horarios:** detecta si dos bloques del mismo día se solapan y por cuántos minutos; un bloque que empieza al terminar otro no choca.
- **Situación de promoción:** orienta si el estudiante se promueve, va a recuperación (hasta 2 asignaturas reprobadas) o no se promueve (asistencia menor de 75 %). Es referencial: manda el reglamento del centro.
- **Conversión de notas:** pasa notas de 0-100 a letra (A, B, C, D, F) y a la escala de 4.0 (A 4.0, B 3.0, C 2.0, D 1.0, F 0.0).

## Cinco mejoras para cada rol (25)

Cada rol tiene cinco herramientas propias (el administrador las ve todas; el director también ve las del profesor y el padre o tutor las del estudiante). La lógica está en `ReglasPorRol` y los formularios en `CatalogoMejorasRol`. Los umbrales marcados como referenciales son orientativos y no sustituyen el reglamento del centro.

| Rol | Herramientas |
|---|---|
| Profesor | Ritmo de corrección · Distribución de notas del grupo · Ajuste de notas (con tope de 100) · Reparto del tiempo de clase · Nota final ponderada |
| Estudiante | Plan de estudio semanal · Cuenta regresiva de exámenes · Faltas que aún puedo tener (asistencia mínima 75 %) · Meta de promedio · Sesiones de estudio con pausas |
| Padre o tutor | Presupuesto escolar familiar · Calendario de cuotas · Ahorro para los útiles · Hora de acostarse (referencial) · Tiempo de tareas por grado (regla de 10 minutos, referencial) |
| Director/a | Ocupación de aulas · Estudiantes por docente · Punto de equilibrio · Cumplimiento de días lectivos · Cobertura de horas por asignatura |
| Secretario/a | Espera en la fila de atención · Expediente completo · Agenda de citas · Cuadre de caja · Vencimiento de documentos |

Ninguno de estos formularios pide nombres de personas ni cédulas: solo cifras, fechas y nombres de asignaturas, aulas o documentos.

## Herramientas generales (9)

| Herramienta | Roles |
|---|---|
| Tiempo de evacuación | Director/a, profesor, secretario/a |
| Control del botiquín | Secretario/a, director/a |
| Adultos para una excursión (razones de referencia) | Profesor, director/a, secretario/a |
| Monto en letras (RD$) | Secretario/a, director/a, padre o tutor |
| Días hábiles entre dos fechas | Todos los roles |
| Reparto en grupos | Profesor, director/a, secretario/a |
| Peso de la mochila (referencial) | Estudiante, padre o tutor |
| Hora de salir de casa | Estudiante, padre o tutor |
| Consumo de papel | Secretario/a, director/a |

## Registros guardados y PDF
- **Dónde:** web `/herramientas-registros` (enlace «Mis registros» en cada herramienta) y escritorio, opción «Mis registros».
- **Quién ve qué:** cada usuario ve los suyos; **Administrador y Director** ven los de todos. Eliminar: el dueño o el Administrador (si lo borra otra persona queda en la auditoría `HERRAMIENTA_REGISTRO_ELIMINADO`).
- **PDF:** de un registro (datos + resultado) o del listado completo, desde la web y el escritorio.
- **No se guardan** campos sensibles: en «Retiro de estudiante» no se guardan la cédula ni los PIN (se muestra «(no se guarda)»).
- **Límite:** 200 registros por usuario; al llegar se pide eliminar alguno.
- **Al eliminar una cuenta** (Admin → Usuarios) se borran también sus registros.

### Tablas nuevas (`sql/fase_herramientas_escolares.sql`, ya incluidas en `sql/sige_completo.sql`)
| Tabla | Contenido |
|---|---|
| `herramienta_registros` | Un renglón por cálculo guardado: usuario, herramienta, título, resultado y fecha. |
| `herramienta_registro_datos` | Los campos del formulario de cada registro (orden, etiqueta, valor). |

### Cómo activarlo en una base que ya existe (TiDB Cloud / MySQL)
1. Haz un respaldo (workflow «Respaldo de la base de datos»).
2. Ejecuta el contenido de `sql/fase_herramientas_escolares.sql` en la consola SQL de TiDB (o `mysql ... < sql/fase_herramientas_escolares.sql`). Es idempotente: se puede repetir.
3. Despliega la nueva versión. **Si despliegas antes del paso 2**, las herramientas siguen funcionando; solo «guardar» y «Mis registros» mostrarán el aviso «El guardado aún no está activado».

## Menú plegable, orden y diseño

- **Web** (`/herramientas`): una sección plegable (`<details>`) por grupo —Académico, Docentes, Bienestar y seguridad, Administración, Familia y comunidad, Documentos y códigos— con icono, color de acento y contador. Botones «Expandir todo / Contraer todo»; las herramientas van en orden alfabético dentro de cada grupo. Animaciones CSS (entrada escalonada, giro del indicador, elevación al pasar el cursor) que respetan `prefers-reduced-motion`. Funciona sin JavaScript, compatible con la CSP estricta.
- **Escritorio**: panel lateral con `Accordion` de un `TitledPane` por grupo (icono + contador), buscador que filtra por título/descripción y transición de desvanecido al cambiar de herramienta. Estilos `herr-*` en `view/styles.css`.
- Iconos y colores definidos en `IconosHerramientas`; orden en `CatalogoHerramientas.porGrupo(rol)`.
