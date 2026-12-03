package com.unev.sige.web;

import com.unev.sige.model.AsistenteVirtual;
import java.util.List;

/**
 * Asistente virtual en la web: un botón flotante «Ayuda» abajo a la izquierda que abre un panel de conversación.
 * Las respuestas salen de {@link AsistenteVirtual} por {@code GET /asistente?q=...} (JSON), así la web y el escritorio
 * comparten una sola base de ayuda. El script es un archivo aparte ({@code /asistente.js}) porque la política de
 * seguridad no permite JavaScript dentro de la página. Todo el texto se inserta con {@code textContent}.
 */
public final class AsistenteWeb {
    public static final String RUTA_SCRIPT = "/asistente.js";
    public static final String RUTA_CONSULTA = "/asistente";

    private AsistenteWeb() { }

    /** Etiqueta del script, para el pie de cada página. */
    public static String etiquetaScript() {
        return "<script src='" + RUTA_SCRIPT + "' defer></script>";
    }

    /** Texto como literal de JSON/JavaScript entre comillas dobles, seguro dentro de HTML. */
    static String literal(String t) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : t.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '<', '>', '&', '\'' -> sb.append(String.format("\\u%04x", (int) c));
                default -> {
                    if (c < 0x20 || c == 0x2028 || c == 0x2029) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }

    private static String lista(List<String> l) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < l.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(literal(l.get(i)));
        }
        return sb.append(']').toString();
    }

    /** Respuesta del asistente a una pregunta, como JSON. */
    public static String json(String pregunta) {
        AsistenteVirtual.Respuesta r = AsistenteVirtual.responder(pregunta);
        return "{\"id\":" + literal(r.id()) + ",\"titulo\":" + literal(r.titulo()) + ",\"texto\":" + literal(r.texto())
                + ",\"sugerencias\":" + lista(r.sugerencias()) + "}";
    }

    /** Valor del parámetro {@code q} de una consulta ya decodificada, recortado al máximo permitido. */
    static String recortar(String q) {
        if (q == null) return "";
        return q.length() > AsistenteVirtual.MAX_PREGUNTA ? q.substring(0, AsistenteVirtual.MAX_PREGUNTA) : q;
    }

    /** Script completo: botón flotante, panel y conversación. */
    public static String script() {
        return "(function(){'use strict';var URL_Q=" + literal(RUTA_CONSULTA) + ",MAX=" + AsistenteVirtual.MAX_PREGUNTA
                + ",HOLA=" + literal(AsistenteVirtual.presentacion()) + ",SUG=" + lista(AsistenteVirtual.preguntasSugeridas())
                + ",panel=null,log=null,campo=null,boton=null;"
                + "function el(t,c,x){var e=document.createElement(t);if(c)e.className=c;if(x!==undefined)e.textContent=x;return e;}"
                + "function bajar(){if(log)log.scrollTop=log.scrollHeight;}"
                + "function burbuja(quien,titulo,texto){var b=el('div','asis-msg asis-'+quien);if(titulo)b.appendChild(el('strong','asis-tit',titulo));b.appendChild(el('p','asis-txt',texto));log.appendChild(b);bajar();return b;}"
                + "function chips(lista,donde){var f=el('div','asis-chips');lista.forEach(function(s){var c=el('button','asis-chip',s);c.type='button';c.addEventListener('click',function(){preguntar(s);});f.appendChild(c);});(donde||log).appendChild(f);bajar();}"
                + "function preguntar(q){q=(q||'').trim().slice(0,MAX);if(!q)return;burbuja('yo','',q);campo.value='';var pensando=burbuja('bot','','Escribiendo\\u2026');"
                + "var xhr=new XMLHttpRequest();xhr.open('GET',URL_Q+'?q='+encodeURIComponent(q));xhr.onload=function(){if(pensando.parentNode)pensando.parentNode.removeChild(pensando);"
                + "try{var r=JSON.parse(xhr.responseText);burbuja('bot',r.titulo,r.texto);if(r.sugerencias&&r.sugerencias.length)chips(r.sugerencias);}catch(e){burbuja('bot','','No pude responder ahora. Intenta de nuevo en unos segundos.');}};"
                + "xhr.onerror=function(){if(pensando.parentNode)pensando.parentNode.removeChild(pensando);burbuja('bot','','No hay conexi\\u00f3n con SIGE. Revisa tu internet e intenta de nuevo.');};xhr.send();}"
                + "function abrir(){if(!panel)crear();panel.hidden=false;boton.setAttribute('aria-expanded','true');boton.classList.add('is-abierto');campo.focus();}"
                + "function cerrar(){if(!panel)return;panel.hidden=true;boton.setAttribute('aria-expanded','false');boton.classList.remove('is-abierto');boton.focus();}"
                + "function crear(){panel=el('section','asis-panel');panel.id='asis-panel';panel.hidden=true;panel.setAttribute('role','dialog');panel.setAttribute('aria-label','Asistente virtual de SIGE');"
                + "var cab=el('div','asis-cab');cab.appendChild(el('strong','','Asistente virtual'));var x=el('button','asis-x','\\u00d7');x.type='button';x.setAttribute('aria-label','Cerrar el asistente');x.addEventListener('click',cerrar);cab.appendChild(x);panel.appendChild(cab);"
                + "log=el('div','asis-log');log.setAttribute('role','log');log.setAttribute('aria-live','polite');panel.appendChild(log);"
                + "var f=el('form','asis-form');campo=el('input','asis-campo');campo.type='text';campo.maxLength=MAX;campo.placeholder='Escribe tu problema o duda\\u2026';campo.setAttribute('aria-label','Tu pregunta');campo.autocomplete='off';"
                + "var e=el('button','asis-enviar','Enviar');e.type='submit';f.appendChild(campo);f.appendChild(e);f.addEventListener('submit',function(ev){ev.preventDefault();preguntar(campo.value);});panel.appendChild(f);"
                + "panel.addEventListener('keydown',function(ev){if(ev.key==='Escape'){ev.stopPropagation();cerrar();}});"
                + "document.body.appendChild(panel);burbuja('bot','',HOLA);chips(SUG);}"
                + "document.addEventListener('DOMContentLoaded',function(){boton=el('button','asis-fab');boton.type='button';boton.id='asis-btn';boton.setAttribute('aria-haspopup','dialog');boton.setAttribute('aria-expanded','false');boton.setAttribute('aria-controls','asis-panel');"
                + "boton.appendChild(el('span','asis-fab-i','?'));boton.appendChild(el('span','asis-fab-t','Ayuda'));boton.title='Asistente virtual';"
                + "boton.addEventListener('click',function(){if(panel&&!panel.hidden)cerrar();else abrir();});document.body.appendChild(boton);});})();";
    }
}
