# Separación de datos por centro (etapas 1 y 2)

## Regla
- **ADMIN** ve todos los centros (es quien administra la plataforma).
- **Los demás roles** (dirección, secretaría, docentes, estudiantes, padres) ven solo los datos de **su centro**. Quien no tiene asignación cuenta como del «Centro principal», así que con un solo centro nada cambia.
- Cada persona pertenece a un centro (`usuario_centro`). Una sección pertenece al centro de su profesor (sin profesor: Centro principal).

## Cómo funciona
`AlcanceCentro` guarda el centro de la sesión: la web lo fija en cada petición y el escritorio al iniciar sesión. Las consultas que listan personas añaden `AlcanceCentro.filtro(columna)` a su `WHERE`. Si no existen las tablas de centros, no hay alcance.

## Qué ya está separado (etapa 1)
Directorio de usuarios y búsqueda, solicitudes pendientes y su contador, lista de profesores y de estudiantes, vínculos padre-estudiante, secciones, reporte de inscripciones y boletas entregadas por administración/dirección/secretaría.
Probado con dos centros en la base local de pruebas (`AlcanceCentroTest`).

## Etapa 2 (v1.14.0)
También separados: asistencia por sección y su reporte, conducta (listado general), auditoría, panel de inicio (indicadores) y, en las escrituras, inscribir, registrar conducta y agregar horarios (se rechaza si la persona o la sección es de otro centro, aunque se conozca el id).

## Etapa 3 (v1.14.1)
Anuncios (listado, borrar y activar/desactivar por el centro del autor) y calificaciones (listado por sección y guardado de notas) también se limitan al centro. El aula virtual ya queda acotada por profesor/estudiante, y las inscripciones están protegidas desde la etapa 2.

## Qué falta
Las lecturas por id sueltas (p. ej. un horario concreto) confían en que las pantallas solo ofrecen ids del centro. Antes de usar un solo sistema con varios colegios con datos reales, haz una prueba con dos centros.
La inscripción pública por defecto cae en el Centro principal; la asignación de centro se hace desde «Centros educativos».
