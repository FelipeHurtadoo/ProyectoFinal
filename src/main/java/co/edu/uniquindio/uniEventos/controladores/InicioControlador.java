package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class InicioControlador {

    private UniEventos uniEventos = UniEventos.getInstance();

    @FXML
    void comprar(ActionEvent event) {
        uniEventos.loadStage("/ventanas/compra.fxml", event);
    }

    public void volver(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/login.fxml", actionEvent);
    }

    public void misCompras(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/comprasCliente.fxml", actionEvent);
    }
}
