# Pagos de la suscripción (PayPal)

## Qué hace
En la web, `/planes` permite a la **administración** pagar el plan con PayPal: 1 mes (precio mensual) o 12 meses (precio mensual × 12, sin descuento). Al confirmarse el pago, el plan queda activo y el pago se anota en la auditoría. La dirección solo consulta.

## Cómo funciona
1. El administrador elige plan y meses y pulsa «Pagar … con PayPal». SIGE crea una orden en PayPal (`POST /v2/checkout/orders`) y la guarda como `CREADO` en `pagos_suscripcion`.
2. PayPal pide la aprobación y devuelve a `/planes-pago-retorno?token=<orden>`.
3. SIGE captura la orden y comprueba que **sea de esa persona**, que no esté ya completada y que **moneda (USD) y monto coincidan con lo guardado**. Solo entonces marca `COMPLETADO`, activa el plan (`suscripcion_centro`) y audita, todo en una transacción.
4. Recargar la página de retorno no cobra dos veces (la orden ya figura como completada).

Si el monto no coincide, el pago queda `FALLIDO` y el plan no cambia. Cancelar en PayPal vuelve a `/planes-pago-cancelado` sin cobrar.

## Activación (lo hace el dueño del sistema)
1. Crea una cuenta **PayPal Business** y, en developer.paypal.com, una app: obtendrás un Client ID y un Secret (empieza en **sandbox**, pagos de prueba).
2. En Render, en *Environment*, añade (los escribes tú, no se guardan en Git):
   - `PAYPAL_CLIENT_ID`
   - `PAYPAL_CLIENT_SECRET`
   - `SIGE_URL_PUBLICA` = la dirección pública del sistema (por ejemplo `https://tu-sitio.onrender.com`)
   - `PAYPAL_MODO` = `sandbox` (por defecto) o `live` cuando quieras cobrar dinero real.
3. Ejecuta `sql/fase_pagos.sql` si la base no se migra sola (el ejecutable de escritorio la aplica al arrancar).
Sin esas variables, `/planes` se comporta como antes (cambio manual de plan por la administración).

## Límites
- Pago único por período: **no es una suscripción recurrente**; al vencer hay que renovar a mano. El sistema muestra «Pagado hasta» y avisa (inicio y Planes, para administración y dirección) cuando faltan 7 días o menos y cuando ya venció; nunca bloquea el uso.
- Solo web; el escritorio no cobra.
- Sin facturación fiscal (NCF/ITBIS) ni reembolsos desde el sistema: se hacen en PayPal.
- Probado con pruebas automáticas del cálculo, la lectura de respuestas de PayPal y el cierre del pago en base de datos; **la conexión real con PayPal no se ha probado** hasta usar claves sandbox.
