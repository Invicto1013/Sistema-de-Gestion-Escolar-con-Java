package com.unev.sige.controller;

import com.unev.sige.model.AsistenteVirtual;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Ventana del asistente virtual en el escritorio. Usa la misma base de ayuda que la web ({@link AsistenteVirtual}),
 * funciona sin conexión y no envía nada a servicios externos. Solo hay una ventana abierta: si ya existe, se trae al frente.
 */
final class AsistenteDialogo {

    private static Stage actual;

    private AsistenteDialogo() { }

    static void mostrar(Window dueno) {
        if (actual != null && actual.isShowing()) {
            actual.toFront();
            actual.requestFocus();
            return;
        }
        VBox mensajes = new VBox(8);
        mensajes.setPadding(new Insets(12));
        ScrollPane desplazamiento = new ScrollPane(mensajes);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(desplazamiento, Priority.ALWAYS);

        TextField campo = new TextField();
        campo.setPromptText("Escribe tu problema o duda…");
        campo.setAccessibleText("Tu pregunta");
        HBox.setHgrow(campo, Priority.ALWAYS);
        Button enviar = new Button("Enviar");
        enviar.setDefaultButton(true);
        HBox fila = new HBox(8, campo, enviar);
        fila.setPadding(new Insets(10));
        fila.setAlignment(Pos.CENTER);

        Runnable[] preguntar = new Runnable[1];
        preguntar[0] = () -> {
            String q = campo.getText() == null ? "" : campo.getText().trim();
            if (q.isEmpty()) return;
            campo.clear();
            responder(mensajes, desplazamiento, q, preguntar);
        };
        enviar.setOnAction(e -> preguntar[0].run());
        campo.setOnAction(e -> preguntar[0].run());

        mensajes.getChildren().add(burbuja(AsistenteVirtual.presentacion(), false));
        mensajes.getChildren().add(chips(AsistenteVirtual.preguntasSugeridas(), mensajes, desplazamiento, preguntar));

        VBox raiz = new VBox(desplazamiento, fila);
        Stage ventana = new Stage();
        if (dueno != null) ventana.initOwner(dueno);
        ventana.setTitle("Asistente virtual · SIGE");
        ventana.setScene(new Scene(raiz, 420, 560));
        ventana.setMinWidth(320);
        ventana.setMinHeight(360);
        ventana.setOnHidden(e -> actual = null);
        actual = ventana;
        ventana.show();
        campo.requestFocus();
    }

    private static void responder(VBox mensajes, ScrollPane desplazamiento, String q, Runnable[] preguntar) {
        mensajes.getChildren().add(burbuja(q, true));
        AsistenteVirtual.Respuesta r = AsistenteVirtual.responder(q);
        mensajes.getChildren().add(burbuja(r.titulo() + "\n\n" + r.texto(), false));
        if (!r.sugerencias().isEmpty()) {
            mensajes.getChildren().add(chips(r.sugerencias(), mensajes, desplazamiento, preguntar));
        }
        mensajes.layout();
        desplazamiento.setVvalue(1.0);
    }

    private static Label burbuja(String texto, boolean usuario) {
        Label l = new Label(texto);
        l.setWrapText(true);
        l.setMaxWidth(330);
        l.setPadding(new Insets(8, 12, 8, 12));
        l.setAccessibleText((usuario ? "Tú: " : "Asistente: ") + texto);
        l.setStyle(usuario
                ? "-fx-background-color:#0f766e;-fx-text-fill:white;-fx-background-radius:12;"
                : "-fx-background-color:#eef4f7;-fx-text-fill:#1f2937;-fx-background-radius:12;");
        VBox.setMargin(l, new Insets(0));
        l.setAlignment(usuario ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return l;
    }

    private static FlowPane chips(List<String> sugerencias, VBox mensajes, ScrollPane desplazamiento, Runnable[] preguntar) {
        FlowPane f = new FlowPane(6, 6);
        for (String s : sugerencias) {
            Button b = new Button(s);
            b.setStyle("-fx-background-color:white;-fx-border-color:#0f766e;-fx-text-fill:#0f766e;-fx-border-radius:14;-fx-background-radius:14;-fx-font-size:11px;");
            b.setOnAction(e -> responder(mensajes, desplazamiento, s, preguntar));
            f.getChildren().add(b);
        }
        return f;
    }
}
