# Separación de datos por centro (etapa 1)

## Regla
- **ADMIN** ve todos los centros (es quien administra la plataforma).
- **Los demás roles** (dirección, secretaría, docentes, estudiantes, padres) ven solo los datos de **su centro**. Quien no tiene asignación cuenta como del «Centro principal», así que con un solo centro nada cambia.
- Cada persona pertenece a un centro (`usuario_centro`). Una sección pertenece al centro de su profesor (sin profesor: Centro principal).

## Cómo funciona
`AlcanceCentro` guarda el centro de la sesión: la web lo fija en cada petición y el escritorio al iniciar sesión. Las consultas que listan personas añaden `AlcanceCentro.filtro(columna)` a su `WHERE`. Si no existen las tablas de centros, no hay alcance.

## Qué ya está separado (etapa 1)
Directorio de usuarios y búsqueda, solicitudes pendientes y su contador, lista de profesores y de estudiantes, vínculos padre-estudiante, secciones, reporte de inscripciones y boletas entregadas por administración/dirección/secretaría.
Probado con dos centros en la base local de pruebas (`AlcanceCentroTest`).

## Qué falta (etapa 2)
Asistencia, conducta, inscripciones, horarios, anuncios, aula virtual, auditoría, panel de inicio (indicadores) y calificaciones por docente; y **escrituras** (que una persona no pueda actuar sobre alguien de otro centro aunque conozca el id). Hasta terminar, **no uses un solo sistema para varios colegios con datos reales**.
La inscripción pública por defecto cae en el Centro principal; la asignación de centro se hace desde «Centros educativos».
