package com.unev.sige.web;

import com.unev.sige.model.CentroEducativo;
import com.unev.sige.model.ResumenCentro;
import com.unev.sige.model.TipoCentro;
import com.unev.sige.model.UsuarioCentro;

import java.util.List;

/** HTML de «Centros educativos». Sin estado: se prueba sin servidor ni base de datos. */
final class CentrosWeb {

    private CentrosWeb() { }

    private static String e(String s) { return HerramientasWeb.esc(s == null ? "" : s); }

    private static String csrf(String token) {
        return "<input type='hidden' name='_csrf' value='" + e(token) + "'>";
    }

    /**
     * @param centros  centros con su conteo, o null si la tabla aún no existe
     * @param usuarios personas con su centro (puede ser vacía)
     */
    static String pagina(List<ResumenCentro> centros, List<UsuarioCentro> usuarios, String token, String aviso) {
        StringBuilder b = new StringBuilder(4096);
        b.append("<section class='card'><div class='eyebrow'>CATÁLOGO</div><h1>Centros educativos</h1>")
                .append("<p>Escuelas, liceos y politécnicos. Cada persona (personal, docentes, estudiantes y padres) pertenece a un centro; ")
                .append("las cuentas existentes están en el <b>Centro principal</b>.</p></section>");
        if (aviso != null && !aviso.isEmpty()) b.append("<section class='card' role='status'>").append(e(aviso)).append("</section>");
        if (centros == null) {
            return b.append("<section class='card' role='status'>El catálogo aún no está activado: ejecuta sql/fase_centros_educativos.sql en la base de datos.</section>").toString();
        }
        b.append("<section class='card table-card'><h2>Centros registrados</h2><div class='table-wrap'><table><thead><tr>")
                .append("<th>Código</th><th>Nombre</th><th>Tipo</th><th>Provincia</th><th>Personal</th><th>Docentes</th><th>Estudiantes</th><th>Padres</th><th>Estado</th><th></th>")
                .append("</tr></thead><tbody>");
        for (ResumenCentro r : centros) {
            CentroEducativo c = r.centro();
            b.append("<tr><td>").append(e(c.codigo())).append("</td><td>").append(e(c.nombre())).append("</td><td>").append(e(c.tipo().etiqueta()))
                    .append("</td><td>").append(e(c.provincia())).append("</td><td>").append(r.personal()).append("</td><td>").append(r.docentes())
                    .append("</td><td>").append(r.estudiantes()).append("</td><td>").append(r.padres()).append("</td><td>")
                    .append(c.activo() ? "Activo" : "Inactivo").append("</td><td>");
            if (!c.esPrincipal()) {
                b.append("<form method='post' action='/centros-estado'>").append(csrf(token)).append("<input type='hidden' name='id' value='").append(c.id())
                        .append("'><input type='hidden' name='activo' value='").append(c.activo() ? "0" : "1").append("'><button type='submit'>")
                        .append(c.activo() ? "Desactivar" : "Activar").append("</button></form>");
            }
            b.append("</td></tr>");
        }
        b.append("</tbody></table></div></section>");

        b.append("<section class='card'><h2>Añadir un centro</h2><form class='form-ext' method='post' action='/centros'>").append(csrf(token))
                .append("<label>Código<input name='codigo' required minlength='2' maxlength='20' placeholder='LIC-001'></label>")
                .append("<label>Nombre<input name='nombre' required minlength='3' maxlength='120' placeholder='Liceo Juan Pablo Duarte'></label>")
                .append("<label>Tipo<select name='tipo' required>");
        for (TipoCentro t : TipoCentro.values()) {
            b.append("<option value='").append(t.name()).append("'>").append(e(t.etiqueta())).append("</option>");
        }
        b.append("</select></label><label>Provincia<input name='provincia' maxlength='60'></label>")
                .append("<label>Dirección<input name='direccion' maxlength='200'></label>")
                .append("<label>Teléfono<input name='telefono' maxlength='20' inputmode='tel'></label>")
                .append("<button class='primary' type='submit'>Guardar centro</button></form></section>");

        b.append("<section class='card'><h2>Asignar una persona a un centro</h2>");
        if (usuarios == null || usuarios.isEmpty()) {
            b.append("<p>No hay personas para asignar.</p>");
        } else {
            b.append("<form class='form-ext' method='post' action='/centros-asignar'>").append(csrf(token))
                    .append("<label>Persona<select name='usuario' required>");
            for (UsuarioCentro u : usuarios) {
                b.append("<option value='").append(u.idUsuario()).append("'>").append(e(u.nombre())).append(" · ").append(e(u.rol()))
                        .append(" · ").append(e(u.centro())).append("</option>");
            }
            b.append("</select></label><label>Centro<select name='centro' required>");
            for (ResumenCentro r : centros) {
                if (r.centro().activo()) {
                    b.append("<option value='").append(r.centro().id()).append("'>").append(e(r.centro().nombre())).append("</option>");
                }
            }
            b.append("</select></label><button class='primary' type='submit'>Asignar</button></form>");
        }
        return b.append("</section>").toString();
    }
}
