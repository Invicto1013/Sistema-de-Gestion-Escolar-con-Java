# Entrar a SIGE con un código QR

En la pantalla de inicio de sesión hay un enlace **«Entrar con un código QR»** (`/acceso-qr`). La página muestra un QR que abre la web de SIGE al escanearlo con la cámara del teléfono; después la persona inicia sesión con su correo y contraseña (y 2FA si la tiene).

## Dirección que lleva el QR
1. Variable de entorno **`SIGE_URL_PUBLICA`** (recomendada), por ejemplo `https://mi-sige.onrender.com`. Solo se acepta `http(s)://` con formato válido.
2. Si no existe, se usa el encabezado `Host` de la petición (solo si tiene forma válida) y `https` cuando el sitio va detrás de un proxy de confianza.
3. Si la dirección es `localhost`, la página avisa de que un teléfono no podrá abrirla.

## Seguridad
- El QR contiene únicamente la dirección del sitio: ni sesiones, ni tokens, ni claves.
- No evita el inicio de sesión ni la verificación en dos pasos.
- La página incluye botón **Imprimir** para pegar el QR en carteles del centro.

## Pruebas
`AccesoQrTest` cubre la elección de la dirección, el rechazo de entradas inválidas, el aviso de localhost y el enlace del inicio de sesión.
