package com.unev.sige.web;

import com.unev.sige.model.CatalogoPlanes;
import com.unev.sige.model.PagoPlan;
import com.unev.sige.model.PagoRegistro;
import java.util.List;
import com.unev.sige.model.PlanServicio;
import com.unev.sige.model.Rol;
import com.unev.sige.model.SuscripcionCentro;

/** HTML de «Planes de servicio». Sin estado: se prueba sin servidor ni base de datos. */
final class PlanesWeb {

    /** Icono de pantalla en trazo fino, igual para todos los planes; el plan vigente se resalta con el nombre en negrita. */
    private static final String ICONO = "<svg viewBox='0 0 64 48' width='64' height='48' fill='none' stroke='currentColor' stroke-width='3' "
            + "stroke-linecap='square'><rect x='10' y='4' width='44' height='30'/><path d='M2 42h60'/></svg>";

    private PlanesWeb() { }

    /**
     * @param actual     suscripción vigente, o null si aún no hay tablas/filas
     * @param usuarios   usuarios activos, o -1 si no se pudo contar
     * @param aviso      mensaje opcional (ya escapado por quien lo arma o texto plano; aquí se escapa)
     */
    static String pagina(Rol rol, SuscripcionCentro actual, int usuarios, String csrf, String aviso) {
        return pagina(rol, actual, usuarios, csrf, aviso, PagosVista.NINGUNO);
    }

    /** Estado de los pagos en línea para mostrar: si están activos, el modo, hasta cuándo está pagado y el historial. */
    record PagosVista(boolean activo, boolean enVivo, String hasta, List<PagoRegistro> recientes, String alerta) {
        PagosVista(boolean activo, boolean enVivo, String hasta, List<PagoRegistro> recientes) {
            this(activo, enVivo, hasta, recientes, null);
        }

        static final PagosVista NINGUNO = new PagosVista(false, false, null, List.of(), null);
    }

    static String pagina(Rol rol, SuscripcionCentro actual, int usuarios, String csrf, String aviso, PagosVista pagos) {
        PlanServicio vigente = actual == null ? null : CatalogoPlanes.buscar(actual.codigoPlan()).orElse(null);
        boolean cambia = CatalogoPlanes.puedeCambiar(rol);
        StringBuilder b = new StringBuilder(4096);
        b.append("<section class='card plan-hero'><div class='eyebrow'>SUSCRIPCIÓN</div><h1>Planes de servicio</h1><hr class='plan-linea'>")
                .append("<p>Elige el plan ideal para el tamaño de tu centro. Los límites son informativos: ")
                .append("no bloquean a nadie, avisan cuándo conviene subir de plan.</p></section>");
        if (aviso != null && !aviso.isEmpty()) b.append("<section class='card plan-aviso' role='status'>").append(HerramientasWeb.esc(aviso)).append("</section>");
        if (pagos.alerta() != null && !pagos.alerta().isEmpty()) {
            b.append("<section class='card plan-aviso' role='alert'>").append(HerramientasWeb.esc(pagos.alerta())).append("</section>");
        }
        if (pagos.activo() && !pagos.enVivo()) {
            b.append("<section class='card plan-aviso' role='status'>Pagos en modo de <strong>prueba</strong> (sandbox de PayPal): no se cobra dinero real.</section>");
        }
        if (vigente != null) b.append(actual(vigente, actual, usuarios));
        else b.append("<section class='card plan-aviso' role='status'>Aún no hay un plan registrado. Ejecuta sql/fase_planes_servicio.sql en la base de datos para activarlo.</section>");
        b.append("<div class='plan-rejilla' role='list'>");
        int i = 0;
        for (PlanServicio p : CatalogoPlanes.todos()) {
            boolean esActual = vigente != null && vigente.codigo().equals(p.codigo());
            b.append("<article role='listitem' class='plan-tarjeta").append(esActual ? " plan-actual" : "").append("' style='--acento:").append(p.acento())
                    .append(";--i:").append(i++).append("'>");
            if (esActual) b.append("<span class='plan-etiqueta'>Plan actual</span>");
            b.append("<div class='plan-icono' aria-hidden='true'>").append(ICONO).append("</div><h2>").append(HerramientasWeb.esc(p.nombre())).append("</h2>")
                    .append("<p class='plan-precio'><span>US$</span> ").append(CatalogoPlanes.precio(p.precioMensual())).append("<small> / mes</small></p>")
                    .append("<p class='plan-usuarios'>").append(p.ilimitado() ? "Usuarios sin límite" : p.maxUsuarios() + " usuarios").append("</p>")
                    .append("<p class='plan-resumen'>").append(HerramientasWeb.esc(p.resumen())).append("</p><ul>");
            for (String linea : p.incluye()) b.append("<li>").append(HerramientasWeb.esc(linea)).append("</li>");
            b.append("</ul>");
            if (cambia && pagos.activo()) {
                b.append("<form method='post' action='/planes-pagar' class='plan-pago'><input type='hidden' name='_csrf' value='").append(HerramientasWeb.esc(csrf))
                        .append("'><input type='hidden' name='plan' value='").append(p.codigo()).append("'>")
                        .append("<label>Pagar <select name='meses'>");
                for (int m : PagoPlan.MESES_VALIDOS) {
                    b.append("<option value='").append(m).append("'>").append(m == 1 ? "1 mes" : m + " meses").append(" · US$ ")
                            .append(CatalogoPlanes.precio(p.precioMensual() * m)).append("</option>");
                }
                b.append("</select></label><button class='primary' type='submit'>").append(esActual ? "Renovar" : "Pagar y cambiar a " + HerramientasWeb.esc(p.nombre()))
                        .append(" con PayPal</button></form>");
            } else if (cambia && !esActual) {
                b.append("<form method='post' action='/planes'><input type='hidden' name='_csrf' value='").append(HerramientasWeb.esc(csrf))
                        .append("'><input type='hidden' name='plan' value='").append(p.codigo()).append("'><button class='primary' type='submit'>Cambiar a ")
                        .append(HerramientasWeb.esc(p.nombre())).append("</button></form>");
            }
            b.append("</article>");
        }
        b.append("</div>");
        if (!cambia) b.append("<p class='plan-nota'>Solo la administración puede cambiar el plan.</p>");
        if (pagos.hasta() != null) b.append("<p class='plan-nota'>Pagado hasta el <strong>").append(HerramientasWeb.esc(pagos.hasta())).append("</strong>.</p>");
        if (!pagos.recientes().isEmpty()) {
            b.append("<section class='card'><h2>Pagos recientes</h2><table><thead><tr><th>Fecha</th><th>Plan</th><th>Meses</th><th>US$</th><th>Estado</th></tr></thead><tbody>");
            for (PagoRegistro r : pagos.recientes()) {
                b.append("<tr><td>").append(HerramientasWeb.esc(r.fecha())).append("</td><td>").append(HerramientasWeb.esc(r.plan()))
                        .append("</td><td>").append(r.meses()).append("</td><td>").append(HerramientasWeb.esc(r.monto()))
                        .append("</td><td>").append(HerramientasWeb.esc(r.estado())).append("</td></tr>");
            }
            b.append("</tbody></table></section>");
        }
        return b.toString();
    }

    private static String actual(PlanServicio p, SuscripcionCentro s, int usuarios) {
        StringBuilder b = new StringBuilder();
        b.append("<section class='card plan-uso' style='--acento:").append(p.acento()).append("'><h2>")
                .append(p.icono()).append(" Plan actual: ").append(HerramientasWeb.esc(p.nombre())).append("</h2>")
                .append("<p class='plan-meta'>Desde ").append(HerramientasWeb.esc(s.desde())).append(" · registrado por ").append(HerramientasWeb.esc(s.cambiadoPor())).append("</p>");
        if (usuarios >= 0) {
            int pct = Math.min(100, p.porcentajeUso(usuarios));
            String limite = p.ilimitado() ? "sin límite" : "de " + p.maxUsuarios();
            b.append("<p><strong>").append(usuarios).append("</strong> usuarios activos ").append(limite).append(" · ")
                    .append(HerramientasWeb.esc(p.estadoUso(usuarios))).append("</p>");
            if (!p.ilimitado()) {
                String clase = usuarios > p.maxUsuarios() ? " plan-exceso" : pct >= 90 ? " plan-alerta" : "";
                b.append("<div class='plan-barra").append(clase).append("' role='progressbar' aria-valuemin='0' aria-valuemax='100' aria-valuenow='")
                        .append(pct).append("'><span style='width:").append(pct).append("%'></span></div>");
            }
        }
        return b.append("</section>").toString();
    }
}
