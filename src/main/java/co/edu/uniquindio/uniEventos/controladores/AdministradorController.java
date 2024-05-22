package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.event.ActionEvent;

public class AdministradorController {

    private final UniEventos uniEventos = UniEventos.getInstance();

    public void volver(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/login.fxml", actionEvent);
    }

    public void eventos(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/eventos.fxml", actionEvent);
    }

    public void estadisticas(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/estadisticas.fxml", actionEvent);
    }

    public void crearCupones(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/cupones.fxml", actionEvent);
    }

    public void localidades(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/localidades.fxml", actionEvent);
    }
}
