# SIGE v1.10.0 — Novedades

Incluye todo lo de la v1.9.0.

## Precios de los planes
- Esencial **US$ 30**, Estándar **US$ 70** e Institucional **US$ 100** al mes (antes 20 / 50 / 100).

## Trabajar sin internet (fase 1)
- El asistente de primer arranque tiene el botón **«Trabajar sin internet (base local)»**: crea en este equipo una base de datos propia (H2) con todas las tablas y las cuentas de demostración, y el ejecutable funciona sin conexión.
- También se activa con `db.mode=local` en `config.properties` o con la variable `SIGE_MODO=local`.
- La base queda en la carpeta de configuración del usuario, subcarpeta `local` (Windows: `%APPDATA%\SIGE\local`).
- **Límite de esta fase:** la base local es independiente de la nube; los datos no se sincronizan todavía (fase 2). Cambia las contraseñas de las cuentas de demostración antes de usarla con datos reales.
- Detalles en `docs/MODO_SIN_INTERNET.md`.
