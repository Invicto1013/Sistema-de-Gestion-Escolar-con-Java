# SIGE v1.12.0 — Novedades

Incluye todo lo de la v1.11.1.

## Sincronización del modo sin internet (fase 2)
- Nueva opción **«Sincronización»** en el ejecutable (solo en modo sin internet; administración y dirección).
- **Descargar datos de la nube:** reemplaza los datos del equipo por los de la nube. Si hay cambios sin enviar, no descarga para no perderlos.
- **Enviar cambios a la nube:** envía las **asistencias** y **notas** hechas sin conexión. Las notas llevan también el estado de la materia y recalculan el promedio del estudiante, y quedan en la auditoría de la nube.
- **Conflictos:** si la misma fila cambió en la nube y en el equipo, no se toca y se muestra para que se decida. Las notas de un **período cerrado** en la nube no se envían.
- Los datos de la nube (dirección, usuario y contraseña) se escriben una vez en el panel y se guardan solo en ese equipo.
- Detalles y límites en `docs/MODO_SIN_INTERNET.md`.
