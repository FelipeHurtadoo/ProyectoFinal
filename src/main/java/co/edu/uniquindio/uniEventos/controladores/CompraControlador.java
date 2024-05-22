package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.util.List;

public class CompraControlador {
    @FXML
    private TableColumn<Cupon, String> columnaCupon;

    @FXML
    private TableColumn<Cupon, String> columnaHasta;

    @FXML
    private TableColumn<Cupon, String> columnaValor;

    @FXML
    private TableView<Cupon> tablaCupones;

    @FXML
    private TableView<Evento> tablaEventos;

    @FXML
    private TableColumn<Evento, String> colNombre;

    @FXML
    private TableColumn<Evento, String> colCiudad;

    @FXML
    private TableColumn<Evento, String> colImagen;

    @FXML
    private TableColumn<Evento, String> colTipo;

    @FXML
    private TableColumn<Evento, String> colFecha;

    @FXML
    private TextField txtCedulaCliente;

    @FXML
    private ComboBox<Localidad> comboLocalidades;

    @FXML
    private TextField txtCantidad;

    @FXML
    private TextField txtCupon;

    private List<Evento> eventos;

    private final UniEventos uniEventos = UniEventos.getInstance();

    @FXML
    public void initialize() {
        // Configuración de las columnas
        colNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNombre()));
        colCiudad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCiudad()));
        colImagen.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getImagen()));
        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTipo().toString()));
        colFecha.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFecha().toString()));

        // Configurar la columna de imagen para mostrar imágenes
        colImagen.setCellFactory(param -> new TableCell<Evento, String>() {
            private final ImageView imageView = new ImageView();

            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);
                if (empty || imagePath == null) {
                    setGraphic(null);
                } else {
                    try {
                        Image image = new Image(imagePath);
                        imageView.setImage(image);
                        imageView.setFitWidth(50); // Tamaño de la imagen
                        imageView.setPreserveRatio(true);
                        setGraphic(imageView);
                    } catch (Exception e) {
                        System.out.println("Error al cargar la imagen: " + imagePath);
                        System.out.println("Excepción: " + e.getMessage());
                        e.printStackTrace();
                        setGraphic(null); // Mostrar celda vacía si no se puede cargar la imagen
                    }
                }
            }
        });

        tablaEventos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                llenarComboLocalidades(newSelection);
            }
        });

        cargarEventos();

        columnaCupon.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCodigo()));
        columnaValor.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPorcentaje()+""));
        columnaHasta.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFechaFin().toString()));

        ObservableList<Cupon> cuponesObservableList = FXCollections.observableArrayList(uniEventos.enviarCupones());
        tablaCupones.setItems(cuponesObservableList);
    }

    private void cargarEventos() {
        // Supongamos que este método carga los eventos en la lista 'eventos'
        eventos = uniEventos.enviarEventosAleatorios();
        tablaEventos.getItems().setAll(eventos);
    }

    private void llenarComboLocalidades(Evento evento) {
        comboLocalidades.getItems().clear();
        if (evento != null) {
            comboLocalidades.setItems(FXCollections.observableArrayList(evento.getLocalidad()));
        }
    }
    @FXML
    public void realizarCompra(ActionEvent event) throws IOException {
        String cedula = txtCedulaCliente.getText();
        Cliente cliente = buscarCliente(cedula);
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();
        Localidad localidad = comboLocalidades.getSelectionModel().getSelectedItem();
        int cantidad;

        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
        } catch (NumberFormatException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "Cantidad no válida");
            return;
        }

        Cupon cupon = buscarCupon(txtCupon.getText());

        if (!validarDatos(cliente, evento, localidad, cantidad)) {
            return;
        }

        boolean primeraCompra = cliente.isPrimerCompraRealizada();
        boolean primerRegistro = cliente.isPrimerRegistroRealizado();

        uniEventos.procesarCompra(cliente, evento, localidad, cantidad, cupon, primeraCompra, primerRegistro);

        mostrarMensaje(Alert.AlertType.INFORMATION, "Éxito", "Compra realizada con éxito");
    }

    private boolean validarDatos(Cliente cliente, Evento evento, Localidad localidad, int cantidad) {
        if (cliente == null || evento == null || localidad == null || cantidad <= 0) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "Datos incompletos o incorrectos");
            return false;
        }

        if (localidad.getCapacidad() < cantidad) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "La localidad no tiene suficiente capacidad");
            return false;
        }

        return true;
    }

    private Cliente buscarCliente(String cedula) {
        return uniEventos.enviarClientes().stream()
                .filter(cliente -> cliente.getCédula().equals(cedula))
                .findFirst()
                .orElse(null);
    }

    private Cupon buscarCupon(String codigo) {
        return uniEventos.enviarCupones().stream()
                .filter(cupon -> cupon.getCodigo().equals(codigo))
                .findFirst()
                .orElse(null);
    }


    private void mostrarMensaje(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public void volver(ActionEvent actionEvent) {
        uniEventos.loadStage("/ventanas/inicio.fxml", actionEvent);
    }
}