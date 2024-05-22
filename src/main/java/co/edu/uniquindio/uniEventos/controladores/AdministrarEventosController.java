package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.exceptions.CampoObligatorioException;
import co.edu.uniquindio.uniEventos.exceptions.CampoVacioException;
import co.edu.uniquindio.uniEventos.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class AdministrarEventosController implements Initializable {

    private final UniEventos uniEventos = UniEventos.getInstance();
    private ArrayList<Evento> eventos = uniEventos.enviarEventos();
    private ArrayList<Localidad> localidades = UniEventos.enviarLocalidades();
    private ArrayList<Localidad> localidadesSeleccionadas = new ArrayList<>();

    @FXML
    private TableColumn<Evento, String> columnaCiudad;
    @FXML
    private TableColumn<Evento, String> columnaFecha;
    @FXML
    private TableColumn<Evento, String> columnaNombre;
    @FXML
    private TableColumn<Evento, String> columnaTipo;
    @FXML
    private TableView<Evento> tablaEventos;
    @FXML
    private TextField nombre, descripcion, ciudad, direccion, imagen;
    @FXML
    private DatePicker fecha;
    @FXML
    private ComboBox<Localidad> localidad;
    @FXML
    private ComboBox<Tipo> tipo;
    @FXML
    private ImageView imgEliminar, imgAgregar;

    @FXML
    void crear(ActionEvent event) {
        try {
            uniEventos.crearEvento(nombre.getText(), ciudad.getText(), fecha.getValue(), descripcion.getText(), tipo.getSelectionModel().getSelectedItem(), imagen.getText(), direccion.getText(), localidadesSeleccionadas);
            actualizarTabla();
        } catch (CampoVacioException | CampoObligatorioException | IOException e) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void actualizarTabla() {
        ObservableList<Evento> eventosObservableList = FXCollections.observableArrayList(uniEventos.enviarEventos());
        tablaEventos.setItems(eventosObservableList);
    }

    @FXML
    void eliminar(ActionEvent event) {
        try {
            Evento eventoSeleccionado = tablaEventos.getSelectionModel().getSelectedItem();
            if (eventoSeleccionado != null) {
                uniEventos.eliminarEvento(eventoSeleccionado);
                actualizarTabla();
            } else {
                uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se ha seleccionado ningún evento para eliminar");
            }
        } catch (CampoVacioException | IOException e) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    void volver(ActionEvent event) {
        uniEventos.loadStage("/ventanas/admin.fxml", event);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ObservableList<Localidad> localidadesObservableList = FXCollections.observableArrayList(localidades);
        localidad.setItems(localidadesObservableList);

        ObservableList<Tipo> tiposObservableList = FXCollections.observableArrayList(Tipo.values());
        tipo.setItems(tiposObservableList);

        Image imagenAgregar = new Image("/imagenes/agregar.png");
        Image imagenEliminar = new Image("/imagenes/eliminar.png");

        imgAgregar.setImage(imagenAgregar);
        imgEliminar.setImage(imagenEliminar);

        columnaNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNombre()));
        columnaCiudad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCiudad()));
        columnaFecha.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFecha().toString()));
        columnaTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTipo().toString()));

        actualizarTabla();
    }

    public void eliminarLocalidad(ActionEvent actionEvent) {
        Localidad localidadSeleccionada = localidad.getSelectionModel().getSelectedItem();
        if (localidadSeleccionada == null) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se ha seleccionado una localidad para eliminar");
        } else {
            if (localidadesSeleccionadas.remove(localidadSeleccionada)) {
                uniEventos.mostrarMensaje(Alert.AlertType.CONFIRMATION, "Se eliminó la localidad");
            } else {
                uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "La localidad a eliminar no se encuentra");
            }
        }
    }

    public void agregarLocalidad(ActionEvent actionEvent) {
        Localidad localidadSeleccionada = localidad.getSelectionModel().getSelectedItem();
        if (localidadSeleccionada == null) {
            uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "No se ha seleccionado una localidad para agregar");
        } else {
            if (!localidadesSeleccionadas.contains(localidadSeleccionada)) {
                localidadesSeleccionadas.add(localidadSeleccionada);
                uniEventos.mostrarMensaje(Alert.AlertType.CONFIRMATION, "La localidad se agregó correctamente");
            } else {
                uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "La localidad ya se encuentra agregada");
            }
        }
    }

    @FXML
    public void filtrar(ActionEvent actionEvent) {
        Map<String, Double> recaudacionPorCiudad = new HashMap<>();
        ArrayList<Compra> compras = uniEventos.enviarCompras();

        // Calcular la recaudación por ciudad
        for (Compra compra : compras) {
            Evento evento = compra.getEvento();
            String ciudadEvento = evento.getCiudad();
            double totalCompra = compra.getLocalidad().getPrecio() * compra.getCantidad();

            recaudacionPorCiudad.merge(ciudadEvento, totalCompra, Double::sum);
        }

        // Ordenar eventos por recaudación en cada ciudad
        List<Evento> eventosOrdenados = eventos.stream()
                .sorted((e1, e2) -> {
                    double recaudacion1 = recaudacionPorCiudad.getOrDefault(e1.getCiudad(), 0.0);
                    double recaudacion2 = recaudacionPorCiudad.getOrDefault(e2.getCiudad(), 0.0);
                    return Double.compare(recaudacion2, recaudacion1);
                })
                .collect(Collectors.toList());

        // Actualizar la tabla con los eventos ordenados
        ObservableList<Evento> eventosObservableList = FXCollections.observableArrayList(eventosOrdenados);
        tablaEventos.setItems(eventosObservableList);
    }
}
