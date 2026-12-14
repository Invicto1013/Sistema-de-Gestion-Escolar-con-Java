# SIGE v1.11.0 — Novedades

Incluye todo lo de la v1.10.0.

## Pagos con PayPal
- La administración puede **pagar el plan en línea** (1 o 12 meses) desde `/planes`; al confirmarse, el plan se activa y queda en la auditoría.
- Se comprueban la orden, la persona, la moneda y el monto antes de activar nada; recargar no cobra dos veces.
- Se activa solo si defines `PAYPAL_CLIENT_ID`, `PAYPAL_CLIENT_SECRET` y `SIGE_URL_PUBLICA` (modo de prueba por defecto). Ver `docs/PAGOS.md`.
- Nueva tabla `pagos_suscripcion` (`sql/fase_pagos.sql`, repetible).

## Base local
- En modo sin internet, las fechas de la base local se muestran sin conversión de zona horaria (la base H2 no tiene `CONVERT_TZ`).
