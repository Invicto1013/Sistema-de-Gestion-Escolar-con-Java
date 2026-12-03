# Citas bíblicas emergentes

SIGE puede mostrar una cita bíblica como mensaje emergente. El mensaje **desaparece solo a los 10 segundos**.

## Cómo funciona
- **Botón 📖** en la barra superior (web y escritorio): muestra una cita nueva cada vez. Nunca repite la anterior.
- **Una cita al abrir la sesión** (web) o el panel (escritorio), con el enlace **«No mostrar solas»** para desactivarlas. Ese ajuste se recuerda en el navegador (web) o en las preferencias del usuario (escritorio). El botón sigue funcionando aunque se desactiven las automáticas.
- Se cierra antes con la **×** o con **Esc** (web). Mientras el puntero o el teclado están sobre el mensaje, el tiempo se detiene; al salir vuelve a contar 10 segundos.
- Accesible: la web lo anuncia con `role="status"`, respeta el modo oscuro, el alto contraste y `prefers-reduced-motion`, y se adapta a móvil.

## Texto de las citas
Son versículos completos de la **Reina-Valera 1909**, que es de dominio público, con su ortografía original (por eso aparece «á» o «guiaráme»). Son **126 citas**, copiadas y contrastadas una a una con el texto completo de esa versión (sin encabezados de salmo). Otras versiones, como la Reina-Valera 1960, tienen derechos de autor y no se incluyen.

Para añadir citas, edita la lista de `CitasBiblicas.java` usando solo versículos completos de la misma versión; `CitasBiblicasTest` comprueba el formato y que no haya referencias repetidas.

## Dónde está el código
- `model/CitasBiblicas` — lista de citas, selección al azar sin repetir y los 10 segundos (`SEGUNDOS_VISIBLE`).
- `web/CitasBiblicasWeb` — botón, script `/citas.js` y estilos (en `styles.css`).
- `controller/CitaEmergente` — mensaje emergente de JavaFX (`Popup`) y preferencia de citas automáticas.
