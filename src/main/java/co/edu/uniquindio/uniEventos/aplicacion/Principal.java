package co.edu.uniquindio.uniEventos.aplicacion;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Principal extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/ventanas/login.fxml"));
        primaryStage.setTitle("UniEventos");
        primaryStage.setScene(new Scene(root, 1300, 500));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}