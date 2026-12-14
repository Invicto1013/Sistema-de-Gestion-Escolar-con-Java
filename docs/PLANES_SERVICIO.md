# Planes de servicio

Suscripción del software por centro: **Esencial** (hasta 150 usuarios), **Estándar** (hasta 600) e **Institucional** (sin límite).

- Los planes, precios (US$/mes de referencia) y límites viven en `CatalogoPlanes`; se ajustan ahí. Precios actuales: Esencial US$ 30, Estándar US$ 70 e Institucional US$ 100 al mes.
- El plan contratado se guarda en `suscripcion_centro` (una fila por cambio; vale la más reciente). Sin FK a `usuarios`, para no bloquear su borrado.
- Los límites son **informativos**: no bloquean el acceso. La pantalla muestra uso, barra de progreso y aviso «Cerca del límite» (≥ 90 %) o «Excede el límite».
- Roles: ADMIN ve y cambia el plan; DIRECTOR solo consulta. Web: `/planes`. Escritorio: «Planes de servicio».
- Activación: ejecutar `sql/fase_planes_servicio.sql` (idempotente; siembra «Estándar» solo si la tabla está vacía). Sin la tabla, la pantalla muestra el catálogo y un aviso.
- El cobro en línea con PayPal es opcional y se describe en `docs/PAGOS.md`; no incluye facturación fiscal.
