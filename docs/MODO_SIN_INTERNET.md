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

## Sincronización (fase 2)
Opción **«Sincronización»** del menú (solo en modo local; administración y dirección):
1. **Descargar datos de la nube** (con internet): copia todas las tablas (menos sesiones, bitácoras, auditoría y pagos) a la base local y guarda una «base» con la huella de asistencias y notas.
2. Trabaja sin conexión.
3. **Enviar cambios a la nube** (con internet): compara cada asistencia/nota local con la base y con la nube.
   - Nueva o cambiada solo en el equipo → se envía (las notas con estado de la materia y promedio recalculado, y auditoría).
   - Cambiada en ambos lados → **conflicto**: no se toca y se lista.
   - Nota de un período cerrado en la nube → se omite y se lista.
   - Los borrados no se envían.
Descargar no pisa cambios sin enviar (avisa). La dirección, usuario y contraseña de la nube se guardan en `config.properties` de ese equipo.

## Límites
- Solo asistencias y notas se **envían**; el resto (usuarios, matrículas, horarios…) se mantiene al día **bajando** datos. Lo que se cree localmente en otras tablas no sube.
- Descargar copia también las cuentas de usuario (con contraseñas cifradas) al equipo: úsalo solo en equipos de confianza.
- Las pruebas usan dos bases H2 (una hace de nube); **la conexión real a MySQL/TiDB desde el ejecutable no se ha probado**.
- La base local no tiene contraseña propia; protege el equipo y la carpeta.
- Las cuentas de demostración vienen del script: cambia sus contraseñas.
- La versión web sigue usando la nube.

## Cómo se verifica
`AdaptadorSqlLocalTest` y `ModoLocalTest` crean el esquema completo en H2 y ejecutan DAOs reales. `SincronizadorTest` usa dos bases H2 (una hace de nube) para descargar, enviar, conflictos y período cerrado.

## Siguiente fase
Resolución guiada de conflictos, más tablas enviables (conducta, aula) y sincronización automática al detectar internet.
