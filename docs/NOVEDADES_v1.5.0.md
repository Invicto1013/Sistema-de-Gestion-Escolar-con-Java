# SIGE v1.5.0 — Novedades

Reúne todo lo añadido desde la v1.4.0. El ejecutable de escritorio (JAR y paquetes por sistema operativo) incluye cada una de estas mejoras; `empaquetar.bat` y `EmpaquetadoTest` lo verifican.

## Marca y presentación
- Nombre visible **SIGE Education RD** en ventanas, web, boleta, correo y app instalable. Los códigos técnicos (`SIGE-aaaa-nnnnn`), paquetes y el nombre del `.jar` no cambian.
- Página de **planes** con tarjetas de precios (US$ 20 / 50 / 100) y barra superior clara con enlaces en mayúsculas ligeras.
- Entrada a la web con un **código QR** (`/acceso-qr`, ver `docs/ACCESO_QR.md`).

## Estabilidad y agilidad
- Diez mejoras de arranque, reintentos, caché, compresión gzip, ETag y cierre ordenado (ver `docs/ESTABILIDAD_AGILIDAD.md`).
- El ejecutable lleva los scripts de base de datos y los aplica solo (`MigracionesBD`).

## Herramientas escolares (de 66 a 101)
- 5 herramientas académicas: nota necesaria en el final, cuadro de honor, choque de horarios, situación de promoción y conversión de notas.
- 25 herramientas por rol (5 para profesor, estudiante, padre o tutor, director/a y secretario/a). El director ve también las del profesor y el padre o tutor las del estudiante.
- 5 herramientas generales: tiempo de evacuación, control del botiquín, adultos para una excursión, monto en letras (RD$) y días hábiles entre dos fechas.

## Seguridad
- Las contraseñas **muy comunes** (como `password1`) se rechazan en el registro, el cambio de clave y el alta de personal, porque todo pasa por `PoliticaContrasena`.
- Nueva cabecera `X-Permitted-Cross-Domain-Policies: none`.

## Actualizar una instalación existente
Vuelve a empaquetar el ejecutable (`empaquetar.bat`) o descarga el paquete de la v1.5.0 del Release. No hay scripts SQL nuevos en esta versión; los anteriores se aplican solos si `SIGE_AUTO_MIGRAR` lo permite.
