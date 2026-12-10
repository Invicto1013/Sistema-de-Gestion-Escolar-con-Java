# Aviso de actualización (ejecutable)

## Qué hace
Al abrir el panel principal, el ejecutable consulta en segundo plano `https://api.github.com/repos/Invicto1013/Sistema-de-Gestion-Escolar-con-Java/releases/latest`. Si la última versión publicada es **mayor** que la instalada (`AcercaDe.VERSION`), muestra un aviso con cuatro opciones:

| Botón | Efecto |
|---|---|
| Descargar | Abre en el navegador el `.zip` de tu sistema (`sige-vX.Y.Z-windows.zip`, `-macos` o `-linux`) del Release. |
| Ver novedades | Abre la página del Release. |
| Omitir esta versión | No vuelve a avisar de esa versión (sí de una posterior). |
| Más tarde | Cierra el aviso; volverá a aparecer en el próximo arranque. |

## Qué no hace
No instala ni reemplaza el programa solo: se descarga el paquete, se extrae y se abre. La configuración (`%APPDATA%\SIGE`) y los datos se conservan, y los scripts de base de datos pendientes se aplican al arrancar.

## Seguridad y fallos
- Solo lee un número de versión de una dirección fija de GitHub (HTTPS). No descarga ni ejecuta nada sin que la persona pulse «Descargar».
- Sin internet, con límite de la API de GitHub o con cualquier error, no pasa nada: no aparece aviso y el programa sigue normal (tiempo máximo de espera: 8 s, en segundo plano).
- Ignora borradores y versiones preliminares.
- Se desactiva con la variable `SIGE_ACTUALIZACIONES=false` (o `actualizaciones=false` en `config.properties`).

## Para publicar una versión que se detecte
1. Subir `AcercaDe.VERSION`, `docs/NOVEDADES_v<VERSION>.md` y la fila del `change-log`.
2. Fusionar a `main` con el CI en verde.
3. Crear la etiqueta `v<VERSION>` en GitHub: el flujo `release.yml` publica el Release con los tres paquetes y a partir de ahí los ejecutables antiguos lo detectan.
