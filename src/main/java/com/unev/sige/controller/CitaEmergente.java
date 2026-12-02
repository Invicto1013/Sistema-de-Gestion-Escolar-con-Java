package com.unev.sige.controller;

import com.unev.sige.model.CitasBiblicas;
import java.util.Random;
import java.util.prefs.Preferences;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * Mensaje emergente con una cita bíblica en el escritorio: aparece abajo a la derecha de la ventana y desaparece solo
 * a los {@link CitasBiblicas#SEGUNDOS_VISIBLE} segundos. Se detiene mientras el puntero está encima y se cierra con la
 * «×». Las citas automáticas (una al abrir el panel) se pueden desactivar; el botón de la barra superior siempre funciona.
 */
final class CitaEmergente {

    private static final String CLAVE_AUTO = "citas.automaticas";
    private static final Random AZAR = new Random();
    private static Popup actual;
    private static PauseTransition reloj;
    private static Timeline barra;
    private static CitasBiblicas.Cita anterior;

    private CitaEmergente() { }

    /** Indica si las citas deben aparecer solas al abrir el panel. */
    static boolean automaticas() {
        try {
            return Preferences.userNodeForPackage(CitaEmergente.class).getBoolean(CLAVE_AUTO, true);
        } catch (RuntimeException e) {
            return true;
        }
    }

    private static void guardarAutomaticas(boolean valor) {
        try {
            Preferences.userNodeForPackage(CitaEmergente.class).putBoolean(CLAVE_AUTO, valor);
        } catch (RuntimeException ignorada) {
            // Sin preferencias disponibles: se mantiene el valor por defecto.
        }
    }

    /** Cierra el mensaje que esté a la vista, si lo hay. */
    static void cerrar() {
        if (reloj != null) reloj.stop();
        if (barra != null) barra.stop();
        if (actual != null) actual.hide();
        actual = null;
        reloj = null;
        barra = null;
    }

    /** Muestra una cita nueva sobre la ventana indicada. {@code auto} añade el enlace para no mostrar citas solas. */
    static void mostrar(Window ventana, boolean auto) {
        if (ventana == null || !ventana.isShowing()) return;
        cerrar();
        CitasBiblicas.Cita cita = CitasBiblicas.aleatoriaDistinta(AZAR, anterior);
        anterior = cita;

        Label texto = new Label("«" + cita.texto() + "»");
        texto.setWrapText(true);
        texto.setMaxWidth(360);
        texto.setStyle("-fx-font-style:italic;-fx-font-size:14px;-fx-text-fill:#1f2937;");
        Label referencia = new Label(cita.referencia() + " · " + CitasBiblicas.VERSION);
        referencia.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:#0f766e;");

        Button cerrar = new Button("×");
        cerrar.setAccessibleText("Cerrar cita");
        cerrar.setStyle("-fx-background-color:transparent;-fx-text-fill:#526579;-fx-font-size:18px;-fx-padding:0 4 0 4;");
        cerrar.setOnAction(e -> cerrar());
        HBox fila = new HBox(8, referencia, new Region(), cerrar);
        HBox.setHgrow(fila.getChildren().get(1), Priority.ALWAYS);
        fila.setAlignment(Pos.CENTER_LEFT);

        ProgressBar progreso = new ProgressBar(1);
        progreso.setMaxWidth(Double.MAX_VALUE);
        progreso.setPrefHeight(5);
        progreso.setFocusTraversable(false);

        VBox caja = new VBox(8, texto, fila);
        if (auto) {
            Button nosolas = new Button("No mostrar solas");
            nosolas.setStyle("-fx-background-color:transparent;-fx-text-fill:#526579;-fx-underline:true;-fx-font-size:11px;-fx-padding:0;");
            nosolas.setOnAction(e -> {
                guardarAutomaticas(false);
                cerrar();
            });
            caja.getChildren().add(nosolas);
        }
        caja.getChildren().add(progreso);
        caja.setPadding(new Insets(14, 16, 12, 16));
        caja.setMaxWidth(400);
        caja.setStyle("-fx-background-color:#ffffff;-fx-border-color:#d8e0e8 #d8e0e8 #d8e0e8 #0f766e;-fx-border-width:1 1 1 5;"
                + "-fx-background-radius:10;-fx-border-radius:10;-fx-effect:dropshadow(gaussian,rgba(23,50,77,0.28),18,0.2,0,4);");
        caja.setAccessibleText("Cita bíblica: " + cita.enUnaLinea());

        Popup popup = new Popup();
        popup.setAutoHide(false);
        popup.setHideOnEscape(true);
        popup.getContent().add(caja);
        actual = popup;

        reloj = new PauseTransition(Duration.seconds(CitasBiblicas.SEGUNDOS_VISIBLE));
        reloj.setOnFinished(e -> cerrar());
        barra = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(progreso.progressProperty(), 1)),
                new KeyFrame(Duration.seconds(CitasBiblicas.SEGUNDOS_VISIBLE), new KeyValue(progreso.progressProperty(), 0)));
        caja.setOnMouseEntered(e -> {
            reloj.pause();
            barra.pause();
        });
        caja.setOnMouseExited(e -> {
            reloj.playFromStart();
            barra.playFromStart();
        });

        popup.setOnShown(e -> {
            popup.setX(ventana.getX() + ventana.getWidth() - caja.getWidth() - 24);
            popup.setY(ventana.getY() + ventana.getHeight() - caja.getHeight() - 24);
        });
        popup.show(ventana);
        reloj.play();
        barra.play();
    }
}
