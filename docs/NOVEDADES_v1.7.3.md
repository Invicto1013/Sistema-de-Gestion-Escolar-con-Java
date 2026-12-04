# SIGE v1.7.3 — Novedades

Incluye todo lo de la v1.7.2.

## Corrección
- **Panel del padre/tutor:** mostraba «No se pudieron cargar los datos. Verifica la conexión con MySQL.» aunque la conexión estaba bien. La consulta del panel para el rol PADRE quedaba con las cláusulas pegadas (`…id_padreLEFT JOIN…`) y MySQL/TiDB la rechazaba. Ahora la base de la consulta termina siempre en un espacio, y una prueba lo comprueba para todos los roles. Los demás roles no estaban afectados.
