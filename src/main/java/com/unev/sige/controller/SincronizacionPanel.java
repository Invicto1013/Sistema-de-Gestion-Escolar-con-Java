package com.unev.sige.controller;

import com.unev.sige.data.ConexionBD;
import com.unev.sige.data.ConfiguracionUsuario;
import com.unev.sige.data.Sincronizador;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Sincronización del modo sin internet: bajar los datos de la nube y enviar asistencias y notas hechas sin conexión. */
public final class SincronizacionPanel extends VBox {

    private final Label estado = new Label();
    private final Label resumen = new Label();
    private final TextArea registro = new TextArea();
    private final Button descargar = new Button("Descargar datos de la nube");
    private final Button subir = new Button("Enviar cambios a la nube");
    private final VBox datosNube = new VBox(8);

    public SincronizacionPanel() {
        setSpacing(12);
        estado.setWrapText(true);
        resumen.setWrapText(true);
        registro.setEditable(false);
        registro.setPrefRowCount(12);
        registro.setWrapText(true);
        getChildren().add(Dialogos.titulo("🔄 Sincronización"));
        if (!ConexionBD.modoLocal()) {
            getChildren().add(new Label("La sincronización solo se usa en el modo sin internet (base local). "
                    + "Este equipo trabaja directamente con la nube."));
            return;
        }
        Label ayuda = new Label("1) Con internet, descarga los datos de la nube. 2) Trabaja sin conexión: asistencia y notas. "
                + "3) Cuando vuelvas a tener internet, envía los cambios. Si la misma fila cambió en la nube y aquí, "
                + "no se toca y se te avisa. Los borrados no se envían.");
        ayuda.setWrapText(true);
        construirDatosNube();
        descargar.setOnAction(e -> descargar());
        subir.setOnAction(e -> subir());
        getChildren().addAll(ayuda, datosNube, estado, resumen, new HBox(10, descargar, subir), registro);
        refrescarResumen();
    }

    private void construirDatosNube() {
        datosNube.getChildren().clear();
        if (Sincronizador.nubeConfigurada()) {
            return;
        }
        TextField url = new TextField();
        url.setPromptText("jdbc:mysql://servidor:puerto/sige_db?sslMode=REQUIRED");
        TextField usuario = new TextField();
        PasswordField clave = new PasswordField();
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Dirección de la nube"), url);
        form.addRow(1, new Label("Usuario"), usuario);
        form.addRow(2, new Label("Contraseña"), clave);
        Button guardar = new Button("Guardar datos de la nube");
        Label msg = new Label();
        msg.setWrapText(true);
        guardar.setOnAction(e -> {
            List<String> errores = ConfiguracionUsuario.validar(url.getText(), usuario.getText(), null);
            if (!errores.isEmpty()) {
                msg.setText(String.join("\n", errores));
                return;
            }
            Map<String, String> valores = new LinkedHashMap<>();
            valores.put(ConfiguracionUsuario.CLAVE_URL, url.getText());
            valores.put(ConfiguracionUsuario.CLAVE_USUARIO, usuario.getText());
            valores.put(ConfiguracionUsuario.CLAVE_PASSWORD, clave.getText());
            try {
                ConfiguracionUsuario.guardar(valores);
                ConexionBD.recargar();
                construirDatosNube();
                escribir("Datos de la nube guardados en este equipo.");
            } catch (IOException ex) {
                msg.setText("No se pudieron guardar los datos en este equipo.");
            }
        });
        datosNube.getChildren().addAll(new Label("Para sincronizar, escribe una vez los datos de la nube (se guardan solo en este equipo):"),
                form, guardar, msg);
    }

    private void descargar() {
        if (!Sincronizador.nubeConfigurada()) {
            Dialogos.error("Primero guarda los datos de la nube.");
            return;
        }
        if (!Dialogos.confirmar("Descargar datos", "Esto REEMPLAZA los datos de este equipo por los de la nube. "
                + "Si hay cambios sin enviar, se te avisará antes. ¿Continuar?")) {
            return;
        }
        ejecutar("Descargando datos de la nube…", () -> {
            try (Connection nube = Sincronizador.abrirNube(); Connection local = ConexionBD.obtener()) {
                try {
                    Sincronizador.ResultadoDescarga r = Sincronizador.descargar(nube, local, false);
                    return "Descarga lista: " + r.tablas() + " tablas, " + r.filas() + " filas."
                            + (r.omitidas().isEmpty() ? "" : "\nOmitidas: " + String.join(", ", r.omitidas()));
                } catch (IllegalStateException ex) {
                    return "No se descargó: " + ex.getMessage();
                }
            }
        });
    }

    private void subir() {
        if (!Sincronizador.nubeConfigurada()) {
            Dialogos.error("Primero guarda los datos de la nube.");
            return;
        }
        ejecutar("Enviando cambios a la nube…", () -> {
            try (Connection nube = Sincronizador.abrirNube(); Connection local = ConexionBD.obtener()) {
                Sincronizador.ResultadoSubida r = Sincronizador.subir(nube, local);
                StringBuilder b = new StringBuilder("Enviado: asistencias " + r.asistenciasNuevas() + " nuevas y "
                        + r.asistenciasActualizadas() + " actualizadas; notas " + r.notasNuevas() + " nuevas y "
                        + r.notasActualizadas() + " actualizadas.");
                if (!r.conflictos().isEmpty()) {
                    b.append("\nCONFLICTOS (no se tocaron; revisa cuál valor es el correcto):");
                    r.conflictos().forEach(c -> b.append("\n  • ").append(c));
                }
                if (!r.omitidos().isEmpty()) {
                    b.append("\nOMITIDOS:");
                    r.omitidos().forEach(c -> b.append("\n  • ").append(c));
                }
                return b.toString();
            }
        });
    }

    private interface Trabajo {
        String hacer() throws SQLException;
    }

    private void ejecutar(String inicio, Trabajo trabajo) {
        descargar.setDisable(true);
        subir.setDisable(true);
        estado.setText(inicio);
        Task<String> tarea = new Task<>() {
            @Override
            protected String call() throws Exception {
                return trabajo.hacer();
            }
        };
        tarea.setOnSucceeded(e -> {
            estado.setText("");
            escribir(tarea.getValue());
            descargar.setDisable(false);
            subir.setDisable(false);
            refrescarResumen();
        });
        tarea.setOnFailed(e -> {
            estado.setText("");
            escribir("No se pudo completar. Revisa tu conexión y los datos de la nube. Detalle: " + tarea.getException().getMessage());
            descargar.setDisable(false);
            subir.setDisable(false);
        });
        Thread hilo = new Thread(tarea, "SIGE-Sincronizacion");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void refrescarResumen() {
        Thread h = new Thread(() -> {
            String texto;
            try (Connection local = ConexionBD.obtener()) {
                String ultima = Sincronizador.ultimaDescarga(local);
                int p = Sincronizador.pendientes(local);
                texto = (ultima == null ? "Todavía no has descargado datos de la nube. " : "Última descarga: " + ultima.replace('T', ' ') + ". ")
                        + (ultima == null ? "" : p + " cambio(s) sin enviar.");
            } catch (SQLException ex) {
                texto = "No se pudo leer el estado de la sincronización.";
            }
            String t = texto;
            Platform.runLater(() -> resumen.setText(t));
        }, "SIGE-Sincronizacion-Estado");
        h.setDaemon(true);
        h.start();
    }

    private void escribir(String texto) {
        registro.appendText(java.time.LocalTime.now().withNano(0) + "  " + texto + "\n");
    }
}
