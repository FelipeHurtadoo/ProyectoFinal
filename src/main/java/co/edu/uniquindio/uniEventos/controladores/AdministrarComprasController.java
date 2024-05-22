package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.Compra;
import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class AdministrarComprasController implements Initializable {

    private final UniEventos uniEventos = UniEventos.getInstance();
    @FXML
    private TableColumn<Compra, String> colCantidad;

    @FXML
    private TableColumn<Compra, String> colCliente;

    @FXML
    private TableColumn<Compra, String> colCupon;

    @FXML
    private TableColumn<Compra, String> colEvento;

    @FXML
    private TableColumn<Compra, String> colLocalidad;

    @FXML
    private TableColumn<Compra, String> colValor;

    @FXML
    private TableColumn<Compra, String> colFecha;

    @FXML
    private TableView<Compra> tablaCompras;

    private ObservableList<Compra> comprasObservableList;

    @FXML
    void eliminar(ActionEvent event) throws IOException {
        Compra compraSeleccionada = tablaCompras.getSelectionModel().getSelectedItem();
        if (compraSeleccionada == null) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se seleccionó ninguna compra");
        } else {
            uniEventos.eliminarCompra(compraSeleccionada);
            actualizarTabla();
        }
    }

    @FXML
    void volver(ActionEvent event) {
        uniEventos.loadStage("/ventanas/inicio.fxml", event);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colCantidad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCantidad() + ""));
        colCliente.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCliente().getNombre()));
        colCupon.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCupon() != null ? cellData.getValue().getCupon().getCodigo() : ""));
        colEvento.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEvento().getNombre()));
        colValor.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFactura().getValor2() + ""));
        colLocalidad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLocalidad().getNombre()));
        colFecha.setCellValueFactory(cellData -> {
            if (cellData.getValue().getFactura().getFecha() != null) {
                return new SimpleStringProperty(cellData.getValue().getFactura().getFecha().toString());
            } else {
                return new SimpleStringProperty("Fecha no disponible");
            }
        });

        comprasObservableList = FXCollections.observableArrayList(uniEventos.enviarComprasCliente());
        tablaCompras.setItems(comprasObservableList);
    }

    private void actualizarTabla() {
        comprasObservableList.setAll(uniEventos.enviarComprasCliente());
    }
}
