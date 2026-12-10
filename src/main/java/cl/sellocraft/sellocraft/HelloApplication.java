package cl.sellocraft.sellocraft;

import cl.sellocraft.sellocraft.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {

    private static final String VISTA_PRINCIPAL = "main-view.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        URL vista = HelloApplication.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        FXMLLoader loader = new FXMLLoader(vista);
        Parent root = loader.load();
        MainController controlador = loader.getController();
        Scene scene = new Scene(root);
        stage.setTitle("SelloCraft - Gestión de solicitudes de sellos");
        stage.setScene(scene);
        stage.setMinWidth(860);
        stage.setMinHeight(520);
        stage.setOnHidden(evento -> controlador.cerrarConexion());
        stage.show();

    }


}