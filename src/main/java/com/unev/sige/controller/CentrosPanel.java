package com.unev.sige.controller;

import com.unev.sige.app.SesionActual;
import com.unev.sige.data.CentroDAO;
import com.unev.sige.model.CentroEducativo;
import com.unev.sige.model.ResumenCentro;
import com.unev.sige.model.TipoCentro;
import com.unev.sige.model.UsuarioCentro;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/** Catálogo de centros educativos (escuelas, liceos y politécnicos): alta, activación y asignación de personas. */
public final class CentrosPanel extends VBox {

    private static final String SIN_TABLA = "El catálogo aún no está activado: ejecuta sql/fase_centros_educativos.sql en la base de datos.";

    private final CentroDAO dao = new CentroDAO();
    private final VBox contenido = new VBox(14);
    private final Label aviso = new Label();
    private final TableView<ResumenCentro> tabla = new TableView<>();
    private final TextField codigo = new TextField();
    private final TextField nombre = new TextField();
    private final ComboBox<TipoCentro> tipo = new ComboBox<>(FXCollections.observableArrayList(TipoCentro.values()));
    private final TextField provincia = new TextField();
    private final TextField direccion = new TextField();
    private final TextField telefono = new TextField();
    private final ComboBox<UsuarioCentro> persona = new ComboBox<>();
    private final ComboBox<ResumenCentro> centroDestino = new ComboBox<>();

    public CentrosPanel() {
        setSpacing(12);
        aviso.setWrapText(true);
        aviso.setManaged(false);
        aviso.setVisible(false);
        ScrollPane desplazable = new ScrollPane(contenido);
        desplazable.setFitToWidth(true);
        VBox.setVgrow(desplazable, Priority.ALWAYS);
        getChildren().addAll(Dialogos.titulo("🏢 Centros educativos"),
                new Label("Escuelas, liceos y politécnicos. Cada persona pertenece a un centro; las cuentas existentes están en el Centro principal."),
                aviso, desplazable);
        construir();
        recargar();
    }

    private void construir() {
        tabla.setPrefHeight(230);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.getColumns().add(columna("Código", 90, r -> r.centro().codigo()));
        tabla.getColumns().add(columna("Nombre", 200, r -> r.centro().nombre()));
        tabla.getColumns().add(columna("Tipo", 100, r -> r.centro().tipo().etiqueta()));
        tabla.getColumns().add(columna("Provincia", 110, r -> r.centro().provincia() == null ? "" : r.centro().provincia()));
        tabla.getColumns().add(columna("Personal", 70, r -> String.valueOf(r.personal())));
        tabla.getColumns().add(columna("Docentes", 70, r -> String.valueOf(r.docentes())));
        tabla.getColumns().add(columna("Estudiantes", 85, r -> String.valueOf(r.estudiantes())));
        tabla.getColumns().add(columna("Padres", 60, r -> String.valueOf(r.padres())));
        tabla.getColumns().add(columna("Estado", 70, r -> r.centro().activo() ? "Activo" : "Inactivo"));
        Button estado = new Button("Activar / desactivar el centro seleccionado");
        estado.setOnAction(e -> cambiarEstado());

        codigo.setPromptText("LIC-001");
        nombre.setPromptText("Liceo Juan Pablo Duarte");
        tipo.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(TipoCentro t) { return t == null ? "" : t.etiqueta(); }
            @Override public TipoCentro fromString(String s) { return null; }
        });
        tipo.getSelectionModel().selectFirst();
        telefono.setPromptText("809-555-0100");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        fila(form, 0, "Código", codigo, "Nombre", nombre);
        fila(form, 1, "Tipo", tipo, "Provincia", provincia);
        fila(form, 2, "Dirección", direccion, "Teléfono", telefono);
        Button guardar = new Button("Guardar centro");
        guardar.getStyleClass().add("primary");
        guardar.setOnAction(e -> crear());

        persona.setPrefWidth(380);
        centroDestino.setPrefWidth(260);
        Button asignar = new Button("Asignar");
        asignar.getStyleClass().add("primary");
        asignar.setOnAction(e -> asignar());

        contenido.getChildren().addAll(sub("Centros registrados"), tabla, estado,
                sub("Añadir un centro"), form, guardar,
                sub("Asignar una persona a un centro"), new HBox(10, persona, centroDestino, asignar));
    }

    private static TableColumn<ResumenCentro, String> columna(String titulo, double ancho, java.util.function.Function<ResumenCentro, String> f) {
        TableColumn<ResumenCentro, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private static Label sub(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        return l;
    }

    private static void fila(GridPane g, int fila, String a, javafx.scene.Node na, String b, javafx.scene.Node nb) {
        g.add(new Label(a), 0, fila);
        g.add(na, 1, fila);
        g.add(new Label(b), 2, fila);
        g.add(nb, 3, fila);
        GridPane.setHgrow(na, Priority.ALWAYS);
        GridPane.setHgrow(nb, Priority.ALWAYS);
        if (na instanceof javafx.scene.layout.Region r) r.setMaxWidth(Double.MAX_VALUE);
        if (nb instanceof javafx.scene.layout.Region r) r.setMaxWidth(Double.MAX_VALUE);
    }

    private void recargar() {
        try {
            List<ResumenCentro> centros = dao.listarResumen();
            tabla.setItems(FXCollections.observableArrayList(centros));
            persona.setItems(FXCollections.observableArrayList(dao.listarUsuarios(500)));
            persona.setConverter(new javafx.util.StringConverter<>() {
                @Override public String toString(UsuarioCentro u) { return u == null ? "" : u.nombre() + " · " + u.rol() + " · " + u.centro(); }
                @Override public UsuarioCentro fromString(String s) { return null; }
            });
            centroDestino.setItems(FXCollections.observableArrayList(centros.stream().filter(r -> r.centro().activo()).toList()));
            centroDestino.setConverter(new javafx.util.StringConverter<>() {
                @Override public String toString(ResumenCentro r) { return r == null ? "" : r.centro().nombre(); }
                @Override public ResumenCentro fromString(String s) { return null; }
            });
        } catch (SQLException e) {
            mostrar(CentroDAO.tablaFaltante(e) ? SIN_TABLA : "No se pudo consultar el catálogo: " + e.getMessage(), true);
        }
    }

    private void crear() {
        try {
            CentroEducativo nuevo = CentroEducativo.nuevo(codigo.getText(), nombre.getText(),
                    tipo.getValue() == null ? null : tipo.getValue().name(), provincia.getText(), direccion.getText(), telefono.getText());
            dao.crear(nuevo, SesionActual.getUsuario().getId());
            codigo.clear();
            nombre.clear();
            provincia.clear();
            direccion.clear();
            telefono.clear();
            recargar();
            mostrar("Centro «" + nuevo.nombre() + "» registrado.", false);
        } catch (IllegalArgumentException e) {
            Dialogos.error(e.getMessage());
        } catch (SQLException e) {
            Dialogos.error(CentroDAO.tablaFaltante(e) ? SIN_TABLA : "No se pudo guardar el centro: " + e.getMessage());
        }
    }

    private void cambiarEstado() {
        ResumenCentro sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Dialogos.error("Selecciona un centro de la tabla.");
            return;
        }
        try {
            dao.cambiarEstado(sel.centro().id(), !sel.centro().activo(), SesionActual.getUsuario().getId());
            recargar();
            mostrar("Estado del centro actualizado.", false);
        } catch (IllegalArgumentException e) {
            Dialogos.error(e.getMessage());
        } catch (SQLException e) {
            Dialogos.error("No se pudo cambiar el estado: " + e.getMessage());
        }
    }

    private void asignar() {
        UsuarioCentro p = persona.getValue();
        ResumenCentro c = centroDestino.getValue();
        if (p == null || c == null) {
            Dialogos.error("Elige una persona y un centro.");
            return;
        }
        try {
            dao.asignar(p.idUsuario(), c.centro().id(), SesionActual.getUsuario().getId());
            recargar();
            mostrar(p.nombre() + " quedó asignado/a a «" + c.centro().nombre() + "».", false);
        } catch (IllegalArgumentException e) {
            Dialogos.error(e.getMessage());
        } catch (SQLException e) {
            Dialogos.error("No se pudo asignar: " + e.getMessage());
        }
    }

    private void mostrar(String texto, boolean error) {
        aviso.setText(texto);
        aviso.setManaged(true);
        aviso.setVisible(true);
        aviso.setStyle("-fx-font-weight: bold;" + (error ? " -fx-text-fill: #ef4444;" : ""));
    }
}
