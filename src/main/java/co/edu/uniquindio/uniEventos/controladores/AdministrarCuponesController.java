package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.exceptions.CampoObligatorioException;
import co.edu.uniquindio.uniEventos.exceptions.CampoVacioException;
import co.edu.uniquindio.uniEventos.model.Cupon;
import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class AdministrarCuponesController implements Initializable {

    private final UniEventos uniEventos = UniEventos.getInstance();
    private ArrayList<Cupon> cupones = uniEventos.enviarCupones();
    private Cupon cuponEdicion;

    @FXML
    private TextField codigo;

    @FXML
    private Button bttCargar, bttEditar;

    @FXML
    private DatePicker fin;

    @FXML
    private DatePicker inicio;

    @FXML
    private TextField porcentaje;

    @FXML
    private TableView<Cupon> tablaCupones;

    @FXML
    private TableColumn<Cupon, String> valor, termina, inicia, id;

    private boolean stateEdicion = false;

    @FXML
    void cargar(ActionEvent event) {
        try {
            uniEventos.crearCupon(codigo.getText(), inicio.getValue(), fin.getValue(), porcentaje.getText());
            actualizarTabla();
        } catch (CampoVacioException | CampoObligatorioException | IOException e) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    void editar(ActionEvent event) {
        try {
            uniEventos.editarCupon(cuponEdicion, codigo.getText(), inicio.getValue(), fin.getValue(), porcentaje.getText());
            uniEventos.loadStage("/ventanas/cupones.fxml", event);
            uniEventos.mostrarMensaje(Alert.AlertType.CONFIRMATION, "Edicion realizada");
        } catch (CampoVacioException | CampoObligatorioException | IOException e) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    void eliminar(ActionEvent event) throws IOException {
        if (tablaCupones.getSelectionModel().getSelectedItem() == null) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se ha seleccionado ningún cupón");
            uniEventos.loadStage("/ventanas/cupones.fxml", event);
        } else {
            uniEventos.eliminarCupon(tablaCupones.getSelectionModel().getSelectedItem());
            actualizarTabla();
        }
    }

    @FXML
    void volver(ActionEvent event) {
        uniEventos.loadStage("/ventanas/admin.fxml", event);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bttCargar.setDisable(false);
        bttEditar.setDisable(true);
        id.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCodigo()));
        inicia.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFechaInicio().toString()));
        termina.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFechaFin().toString()));
        valor.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPorcentaje() + ""));

        ObservableList<Cupon> cuponesObservableList = FXCollections.observableArrayList(cupones);
        tablaCupones.setItems(cuponesObservableList);
    }

    @FXML
    public void seleccionar(ActionEvent actionEvent) {
        if (tablaCupones.getSelectionModel().getSelectedItem() == null) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se ha seleccionado ningún cupón");
            return;
        }

        stateEdicion = !stateEdicion;

        if (stateEdicion) {
            cuponEdicion = tablaCupones.getSelectionModel().getSelectedItem();
            if (cuponEdicion != null) {
                codigo.setText(cuponEdicion.getCodigo());
                inicio.setValue(cuponEdicion.getFechaInicio());
                fin.setValue(cuponEdicion.getFechaFin());
                porcentaje.setText(String.valueOf(cuponEdicion.getPorcentaje()));
                bttCargar.setDisable(true);
                bttEditar.setDisable(false);
            } else {
                uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se seleccionó un cupón");
            }
        } else {
            cuponEdicion = null;
            codigo.clear();
            inicio.setValue(null);
            fin.setValue(null);
            porcentaje.clear();
            bttEditar.setDisable(true);
            bttCargar.setDisable(false);
        }
    }

    private void actualizarTabla() {
        ObservableList<Cupon> cuponesObservableList = FXCollections.observableArrayList(uniEventos.enviarCupones());
        tablaCupones.setItems(cuponesObservableList);
    }
}
