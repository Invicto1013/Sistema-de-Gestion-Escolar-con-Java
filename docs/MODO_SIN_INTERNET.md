# Modo sin internet (fase 1)

## Qué hace
El ejecutable de escritorio puede usar una **base local H2** (en modo compatible con MySQL) guardada en el equipo, en lugar de la base en la nube. Así abre y funciona sin conexión.

## Cómo activarlo
1. En la ventana de configuración inicial, pulsa **«Trabajar sin internet (base local)»**; o
2. añade `db.mode=local` a `config.properties`; o
3. define la variable de entorno `SIGE_MODO=local`.

La primera vez se crean las tablas a partir de `sql/sige_completo.sql` (empaquetado en el ejecutable) con las cuentas de demostración. Para volver a la nube, quita `db.mode` y vuelve a configurar la conexión.

## Dónde quedan los datos
`%APPDATA%\SIGE\local\` en Windows; `~/.config/sige/local/` en otros sistemas. Para respaldar, copia esa carpeta con el programa cerrado.

## Límites (fase 1)
- No sincroniza con la nube: cada equipo en modo local tiene sus propios datos.
- La base local no tiene contraseña propia; protege el equipo y la carpeta.
- Las cuentas de demostración se crean igual que en el script: cambia sus contraseñas.
- La versión web sigue usando la nube.

## Cómo se verifica
`AdaptadorSqlLocalTest` y `ModoLocalTest` crean el esquema completo en H2 y ejecutan DAOs reales. El adaptador quita opciones propias de MySQL, reintenta las tablas por orden de claves foráneas y prefija los nombres de índice con la tabla.

## Siguiente fase
Cola de cambios pendientes y sincronización al reconectar (asistencia y notas primero), y después resolución de conflictos.
