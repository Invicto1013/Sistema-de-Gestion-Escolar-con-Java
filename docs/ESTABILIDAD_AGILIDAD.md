# Estabilidad y agilidad: 10 mejoras

| # | Mejora | Dónde | Efecto |
|---|---|---|---|
| 1 | Scripts de base de datos dentro del ejecutable | `pom.xml`, `sql/migraciones.txt`, `MigracionesBD` | Una PC nueva ya no se queda sin tablas: al abrir SIGE se aplican las fases pendientes. |
| 2 | Migraciones con huella SHA-256 | tabla `schema_migraciones` | Cada script se aplica una vez; si cambia, se vuelve a aplicar. Un error se registra y no detiene a los demás. |
| 3 | Reintentos al pedir conexión | `Reintentos`, `ConexionBD.obtener` | Si la base «despierta» (TiDB/Aiven), reintenta 2 veces con espera creciente. |
| 4 | Tiempos máximos de red | `UrlJdbc` | `connectTimeout` 10 s y `socketTimeout` 60 s si la URL no los trae. |
| 5 | Pool precalentado | `ConexionBD.precalentar` | La primera pantalla no paga el costo de abrir la conexión. |
| 6 | Compresión gzip en la web | `CompresionWeb`, `WebApp.send` | HTML y JSON de más de 1 KB viajan comprimidos. |
| 7 | Hoja de estilos en memoria con ETag | `RecursosEstaticos` | `styles.css` se lee una vez y el navegador recibe 304 si no cambió. |
| 8 | Caché de la suscripción (30 s) | `CacheTTL`, `SuscripcionDAO` | Menos consultas repetidas; se vacía al cambiar de plan. |
| 9 | Cierre ordenado del servidor | `WebApp.main` | Con SIGTERM (redespliegue en Render) termina las peticiones en curso y libera el pool. |
| 10 | Diagnóstico al arrancar | `Diagnostico` | El log guarda Java, memoria, espacio, respuesta de la base y estado del pool. |

## Ejecutable
- `pom.xml` copia `sql/fase*.sql` y `sql/aula_virtual.sql` a `/sql` dentro del JAR.
- `empaquetar.bat` revisa el contenido del JAR (índice, scripts y clases clave) y se detiene si falta algo.
- `EmpaquetadoTest` falla si añades una `sql/fase*.sql` sin ponerla en `src/main/resources/sql/migraciones.txt`.

## Reglas
- Requiere la base inicial (`sql/sige_completo.sql`, tabla `usuarios`); si no existe, solo avisa en el log.
- Escritorio: automático. Se desactiva con `SIGE_AUTO_MIGRAR=false`. Web: solo con `SIGE_AUTO_MIGRAR=true`.
- `fase_registro_aprobacion.sql` queda fuera porque su `ALTER` no se puede repetir.
- Los scripts de `migraciones.txt` deben ser repetibles (`IF NOT EXISTS`); si uno falla se anota en el log y se reintenta en el siguiente arranque.
