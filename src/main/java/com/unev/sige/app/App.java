package com.unev.sige.app;

import com.unev.sige.model.AcercaDe;
import com.unev.sige.controller.ConfiguracionInicialDialog;
import com.unev.sige.data.ConexionBD;
import com.unev.sige.data.SesionDAO;
import com.unev.sige.model.ControladorSesion;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Clase principal de la aplicacion JavaFX.
 * Carga la pantalla de Login (login.fxml) al iniciar.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // El ejecutable no lleva credenciales: en un equipo nuevo, el asistente las pide una sola vez.
        if (!ConexionBD.estaConfigurada() && !ConfiguracionInicialDialog.mostrar()) {
            javafx.application.Platform.exit();
            return;
        }
        // Tareas de arranque en segundo plano: no retrasan la ventana de inicio de sesión.
        ConexionBD.precalentar();
        if (com.unev.sige.data.MigracionesBD.habilitadas()) {
            com.unev.sige.data.MigracionesBD.aplicarEnSegundoPlano();
        }
        com.unev.sige.data.Diagnostico.registrarEnSegundoPlano();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/unev/sige/view/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 480, 380);
        Navegacion.aplicarEstilos(scene);

        stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/com/unev/sige/view/icono.png")));
        stage.setTitle(AcercaDe.NOMBRE + " - Inicio de sesion");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Al cerrar la ventana con la sesion abierta, la marca como cerrada en la base de datos.
     */
    @Override
    public void stop() {
        ControladorSesion sesion = SesionActual.getSesion();
        if (sesion != null) {
            try {
                new SesionDAO().cerrar(sesion.getIdSesion());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
