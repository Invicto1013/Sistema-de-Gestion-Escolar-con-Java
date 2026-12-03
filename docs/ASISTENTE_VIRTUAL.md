# Asistente virtual

Ayuda a las personas con los problemas más comunes del proyecto, en lenguaje normal.

## Cómo se usa
- **Web:** botón **«Ayuda»** abajo a la izquierda en todas las páginas, incluida la de inicio de sesión. Se cierra con la × o con Esc.
- **Escritorio:** botón 🤖 en la barra superior; abre una ventana aparte.
- Escribe el problema («no puedo guardar una nota») o pulsa una de las preguntas sugeridas. Cada respuesta ofrece preguntas relacionadas.

## Cómo funciona
- No usa inteligencia artificial en línea ni servicios externos: busca el tema que mejor coincide con la pregunta (sin importar mayúsculas, acentos ni signos) en una base de ayuda escrita a partir del manual, la bitácora de incidentes y las reglas reales del sistema.
- La web consulta `GET /asistente?q=...` (JSON, sin guardar nada; la pregunta se recorta a 200 caracteres). El escritorio llama directo al mismo código, así que **las respuestas son idénticas**.
- No recibe ni guarda datos de estudiantes. Avisa que nunca se escriba aquí una contraseña ni un código.
- Accesible: panel con `role="dialog"`, respuestas anunciadas (`aria-live`), foco al abrir y al cerrar, modo oscuro, alto contraste y movimiento reducido. El texto se inserta siempre como texto, nunca como HTML.

## Temas
Entrar, contraseña olvidada, cuenta bloqueada, requisitos de contraseña, verificación en dos pasos, base de datos sin conexión, página lenta, notas que no se guardan, cálculo de la nota final, corregir notas, cerrar y reabrir períodos, matrícula, secciones, choque de horarios, asistencia, boleta, padres, cuentas y roles, herramientas, Aula virtual, auditoría, tablas del escritorio, QR, instalar en el teléfono, escritorio, modo oscuro, citas, versión, planes, soporte y privacidad.

## Añadir o cambiar un tema
Edita la lista `TEMAS` de `model/AsistenteVirtual.java`: título, texto, frases clave (separadas por «;», sin acentos) y preguntas relacionadas (deben ser títulos de otros temas). `AsistenteVirtualTest` comprueba que cada título lleve a su tema, que no haya repetidos y que todas las sugerencias existan.

## Dónde está el código
- `model/AsistenteVirtual` — base de ayuda y búsqueda.
- `web/AsistenteWeb` — botón, panel, script `/asistente.js` y respuesta JSON (estilos en `styles.css`).
- `controller/AsistenteDialogo` — ventana de JavaFX.
