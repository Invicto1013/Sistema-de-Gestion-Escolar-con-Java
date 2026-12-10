# Catálogo de centros educativos

## Qué hace
Registra escuelas, liceos y politécnicos y asigna a cada persona a un centro. Pantalla web: **Centros educativos** (`/centros`) y la misma opción en el menú del ejecutable de escritorio (desde la v1.8.1), solo ADMIN y DIRECTOR.

## Datos
| Tabla | Contenido |
|---|---|
| `centros_educativos` | `codigo` (único, hasta 20: letras, números y guiones), `nombre` (3–120), `tipo` (ESCUELA, LICEO, POLITECNICO), provincia, dirección, teléfono, `activo`. |
| `usuario_centro` | Una fila por persona: `id_usuario` → `id_centro`. Se borra sola si se elimina la cuenta. |

El script crea el centro `PRINCIPAL` («Centro principal») y asigna a él las cuentas existentes. Una cuenta sin fila cuenta como del Centro principal.

## Reglas
- Solo ADMIN y DIRECTOR crean, activan/desactivan y asignan; el servidor lo comprueba (no basta con ocultar el menú).
- Solo se asigna a centros **activos**. El Centro principal no se desactiva.
- El código se pasa a mayúsculas; un código repetido se rechaza con un mensaje claro.
- Todo cambio queda en la auditoría.

## Pendiente (siguiente fase)
Filtrar las consultas por centro para que cada centro vea solo sus estudiantes, notas y asistencia. Toca casi todos los DAO, por eso no se hizo antes de la presentación del 12 de diciembre.
