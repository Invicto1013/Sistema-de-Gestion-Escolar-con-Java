package com.unev.sige.controller;

import com.unev.sige.data.ComprobadorActualizaciones;
import com.unev.sige.model.AcercaDe;
import com.unev.sige.model.Actualizaciones;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.prefs.Preferences;

/** Avisa al abrir el panel si GitHub tiene una versión más nueva que la instalada. */
final class ActualizacionDialogo {

    private static final String CLAVE_OMITIDA = "actualizacion.omitida";
    private static boolean yaBuscado;

    private ActualizacionDialogo() { }

    /** Busca en segundo plano, una sola vez por ejecución, y muestra el aviso en la ventana de {@code origen}. */
    static synchronized void buscarAlIniciar(Node origen) {
        if (yaBuscado) return;
        yaBuscado = true;
        Thread t = new Thread(() -> ComprobadorActualizaciones.buscar().ifPresent(nueva -> {
            if (!nueva.version().equals(omitida())) Platform.runLater(() -> mostrar(origen, nueva));
        }), "sige-actualizaciones");
        t.setDaemon(true);
        t.start();
    }

    private static void mostrar(Node origen, Actualizaciones.Nueva nueva) {
        if (origen == null || origen.getScene() == null || origen.getScene().getWindow() == null) return;
        ButtonType descargar = new ButtonType("Descargar", ButtonBar.ButtonData.OK_DONE);
        ButtonType novedades = new ButtonType("Ver novedades", ButtonBar.ButtonData.OTHER);
        ButtonType omitir = new ButtonType("Omitir esta versión", ButtonBar.ButtonData.LEFT);
        ButtonType luego = new ButtonType("Más tarde", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.INFORMATION, "", descargar, novedades, omitir, luego);
        a.setTitle("Actualización disponible");
        a.setHeaderText("Hay una versión nueva de SIGE: " + nueva.version());
        a.setContentText("Tienes la versión " + AcercaDe.VERSION + ". Descarga el paquete nuevo, extráelo y ábrelo; "
                + "tu configuración y tus datos se conservan.");
        Dialogos.prepararModal(a, origen.getScene().getWindow());
        ButtonType r = a.showAndWait().orElse(luego);
        if (r == descargar) abrir(nueva.descarga());
        else if (r == novedades) abrir(nueva.paginaRelease());
        else if (r == omitir) guardarOmitida(nueva.version());
    }

    private static void abrir(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
                return;
            }
        } catch (Exception ignorada) {
            // Se muestra la dirección abajo.
        }
        Dialogos.informacion("Abre esta dirección en el navegador:\n" + url);
    }

    private static String omitida() {
        try {
            return Preferences.userNodeForPackage(ActualizacionDialogo.class).get(CLAVE_OMITIDA, "");
        } catch (RuntimeException e) {
            return "";
        }
    }

    private static void guardarOmitida(String version) {
        try {
            Preferences.userNodeForPackage(ActualizacionDialogo.class).put(CLAVE_OMITIDA, version);
        } catch (RuntimeException ignorada) {
            // Sin preferencias: volverá a avisar en el próximo arranque.
        }
    }
}
