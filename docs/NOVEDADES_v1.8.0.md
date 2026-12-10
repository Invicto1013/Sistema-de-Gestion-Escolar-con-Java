# SIGE v1.8.0 — Novedades

Incluye todo lo de la v1.7.3.

## Catálogo de centros educativos
- Nueva pantalla **Centros educativos** (`/centros`) para registrar **escuelas, liceos y politécnicos** con código, nombre, tipo, provincia, dirección y teléfono. Solo **administración y dirección** la ven y la gestionan.
- Cada persona (personal, docentes, estudiantes y padres) pertenece a un centro. Desde la misma pantalla se asigna a quien corresponda y se ve cuántas personas tiene cada centro por grupo.
- **Centro principal:** el script crea este centro y deja en él a todas las cuentas existentes, incluidas las de demostración. Quien no tenga asignación cuenta también como del Centro principal, así que nada queda «fuera de centro».
- Un centro se puede desactivar (no se borra). El Centro principal no se puede desactivar.
- Crear, activar/desactivar y asignar quedan en la **auditoría** (`CENTRO_CREADO`, `CENTRO_ACTIVADO`, `CENTRO_DESACTIVADO`, `USUARIO_CENTRO`).

## Alcance (decisión deliberada)
Esta versión es el **catálogo y la asignación**. Las consultas existentes (notas, asistencia, boletas, matrícula…) **no se filtran por centro todavía**, para no arriesgar lo que ya funciona. Separar los datos por centro es la siguiente fase (ver `docs/CATALOGO_CENTROS.md`).

## Base de datos
- Script `sql/fase_centros_educativos.sql` (repetible, sin `ALTER`, sin `DROP`): tablas `centros_educativos` y `usuario_centro`. El ejecutable lo aplica solo al arrancar; también está en `sql/sige_completo.sql`.
