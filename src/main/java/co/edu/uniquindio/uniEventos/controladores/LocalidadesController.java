package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.exceptions.CampoObligatorioException;
import co.edu.uniquindio.uniEventos.exceptions.CampoVacioException;
import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LocalidadesController implements Initializable {

    private final UniEventos uniEventos = UniEventos.getInstance();
    @FXML
    private TextField nombre, precio, capacidad;

    @FXML
    void crear(ActionEvent event) {
        try{
            uniEventos.crearLocalidad(nombre.getText(), precio.getText(), capacidad.getText());
            nombre.setText("");
            precio.setText("");
            capacidad.setText("");
        }catch (CampoVacioException | CampoObligatorioException | IOException e){
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    void volver(ActionEvent event) {
        uniEventos.loadStage("/ventanas/admin.fxml", event);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
