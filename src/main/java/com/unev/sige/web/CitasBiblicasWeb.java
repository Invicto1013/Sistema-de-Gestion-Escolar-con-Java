package com.unev.sige.web;

import com.unev.sige.model.CitasBiblicas;
import java.util.List;

/**
 * Mensajes emergentes con citas bíblicas en la web: un botón en la barra superior y el script {@code /citas.js}.
 * La cita aparece abajo a la derecha y desaparece sola a los {@link CitasBiblicas#SEGUNDOS_VISIBLE} segundos.
 * Es accesible: se anuncia con {@code role="status"}, se cierra con el botón o con Esc, y se detiene mientras el
 * puntero o el teclado están sobre ella. En la primera página de cada sesión aparece una sola vez; quien no quiera
 * verlas solas lo indica y el botón sigue funcionando.
 */
public final class CitasBiblicasWeb {
    public static final String RUTA_SCRIPT = "/citas.js";

    private static final String ICONO = "<svg viewBox='0 0 24 24' width='20' height='20' aria-hidden='true' focusable='false'>"
            + "<path d='M12 6.5C10 5 7.2 4.6 4.5 5.3v12.2c2.7-.7 5.5-.3 7.5 1.2 2-1.5 4.8-1.9 7.5-1.2V5.3C16.8 4.6 14 5 12 6.5z' fill='none' stroke='currentColor' stroke-width='1.8' stroke-linejoin='round'/>"
            + "<path d='M12 6.5v12.2' stroke='currentColor' stroke-width='1.8'/></svg>";

    private CitasBiblicasWeb() { }

    /** Botón de la barra superior que muestra una cita nueva. */
    public static String boton() {
        return "<button class='cita-btn' id='cita-btn' type='button' aria-label='Mostrar una cita bíblica' title='Cita bíblica'>" + ICONO + "</button>";
    }

    /** Etiqueta del script, para el pie de cada página. */
    public static String etiquetaScript() {
        return "<script src='" + RUTA_SCRIPT + "' defer></script>";
    }

    /** Texto como literal de JavaScript entre comillas dobles, seguro dentro de HTML y de JSON. */
    static String literalJs(String t) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : t.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '<', '>', '&', '\'', ' ', ' ' -> sb.append(String.format("\\u%04x", (int) c));
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }

    /** Script completo (datos de las citas + comportamiento del mensaje emergente). */
    public static String script() {
        StringBuilder datos = new StringBuilder("[");
        List<CitasBiblicas.Cita> citas = CitasBiblicas.todas();
        for (int i = 0; i < citas.size(); i++) {
            if (i > 0) datos.append(',');
            datos.append("{t:").append(literalJs(citas.get(i).texto())).append(",r:").append(literalJs(citas.get(i).referencia())).append('}');
        }
        datos.append(']');
        return "(function(){'use strict';var C=" + datos + ",SEG=" + CitasBiblicas.SEGUNDOS_VISIBLE + ",V=" + literalJs(CitasBiblicas.VERSION) + ",ult=-1,timer=null,toast=null;"
                + "function guardado(a,k,v){try{if(v===undefined)return a.getItem(k);a.setItem(k,v);}catch(e){}return null;}"
                + "function cerrar(){if(timer){clearTimeout(timer);timer=null;}if(toast&&toast.parentNode)toast.parentNode.removeChild(toast);toast=null;}"
                + "function programar(){if(timer)clearTimeout(timer);timer=setTimeout(cerrar,SEG*1000);if(toast){toast.classList.remove('is-paused');var b=toast.querySelector('.cita-barra');if(b){b.style.animation='none';void b.offsetWidth;b.style.animation='';}}}"
                + "function pausar(){if(timer){clearTimeout(timer);timer=null;}if(toast)toast.classList.add('is-paused');}"
                + "function elegir(){var i;do{i=Math.floor(Math.random()*C.length);}while(C.length>1&&i===ult);ult=i;return C[i];}"
                + "function el(tag,cls,txt){var e=document.createElement(tag);if(cls)e.className=cls;if(txt!==undefined)e.textContent=txt;return e;}"
                + "function mostrar(auto){cerrar();var c=elegir();toast=el('div','cita-toast');toast.setAttribute('role','status');toast.setAttribute('aria-live','polite');"
                + "toast.style.setProperty('--cita-seg',SEG+'s');"
                + "var x=el('button','cita-cerrar','\\u00d7');x.type='button';x.setAttribute('aria-label','Cerrar cita');x.addEventListener('click',cerrar);"
                + "toast.appendChild(x);toast.appendChild(el('p','cita-texto','\\u00ab'+c.t+'\\u00bb'));toast.appendChild(el('p','cita-ref',c.r+' \\u00b7 '+V));"
                + "if(auto){var n=el('button','cita-nosolas','No mostrar solas');n.type='button';n.addEventListener('click',function(){guardado(localStorage,'sige-cita-auto','no');cerrar();});toast.appendChild(n);}"
                + "toast.appendChild(el('span','cita-barra'));"
                + "toast.addEventListener('mouseenter',pausar);toast.addEventListener('mouseleave',programar);toast.addEventListener('focusin',pausar);toast.addEventListener('focusout',programar);"
                + "document.body.appendChild(toast);programar();}"
                + "document.addEventListener('DOMContentLoaded',function(){var b=document.getElementById('cita-btn');if(b)b.addEventListener('click',function(){mostrar(false);});"
                + "document.addEventListener('keydown',function(e){if(e.key==='Escape')cerrar();});"
                + "if(b&&document.querySelector('.account')&&guardado(sessionStorage,'sige-cita-vista')===null&&guardado(localStorage,'sige-cita-auto')!=='no'){guardado(sessionStorage,'sige-cita-vista','1');setTimeout(function(){mostrar(true);},1200);}});})();";
    }
}
