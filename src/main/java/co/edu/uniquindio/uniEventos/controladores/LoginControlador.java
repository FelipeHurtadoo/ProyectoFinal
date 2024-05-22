package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.Evento;
import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;

public class LoginControlador {

    private UniEventos uniEventos = UniEventos.getInstance();

    @FXML
    private TextField txtCorreo;

    @FXML
    private PasswordField txtContraseña;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Evento> tablaEventos;

    @FXML
    private TableColumn<Evento, String> colNombre;

    @FXML
    private TableColumn<Evento, String> colCiudad;

    @FXML
    private TableColumn<Evento, String> colDescripcion;

    @FXML
    private TableColumn<Evento, String> colDireccion;

    @FXML
    private TableColumn<Evento, String> colImagen;

    @FXML
    private TableColumn<Evento, String> colTipo;

    @FXML
    private TableColumn<Evento, String> colFecha;

    @FXML
    private TableColumn<Evento, String> colLocalidad;

    private List<Evento> eventos;

    @FXML
    public void initialize() {

        uniEventos.enviarRecordatorios();

        // Configuración de las columnas
        colNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNombre()));
        colCiudad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCiudad()));
        colDescripcion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDescripcion()));
        colDireccion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDireccion()));
        colImagen.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getImagen()));
        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTipo().toString()));
        colFecha.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFecha().toString()));
        colLocalidad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLocalidad().toString()));

        // Configurar la columna de imagen para mostrar imágenes
        colImagen.setCellFactory(param -> new TableCell<Evento, String>() { // Especifica los tipos Evento y String aquí
            private final ImageView imageView = new ImageView();

            @Override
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
        cargarEventos();
    }

    private void cargarEventos() {
        // Supongamos que este método carga los eventos en la lista 'eventos'
        eventos = uniEventos.enviarEventosAleatorios();
        tablaEventos.getItems().setAll(eventos);
    }

    @FXML
    void buscarEvento(ActionEvent event) {
        String busqueda = txtBuscar.getText().toLowerCase();
        List<Evento> eventosFiltrados = eventos.stream()
                .filter(e -> e.getNombre().toLowerCase().contains(busqueda) ||
                        e.getCiudad().toLowerCase().contains(busqueda) ||
                        e.getTipo().toString().toLowerCase().contains(busqueda))
                .collect(Collectors.toList());
        tablaEventos.getItems().setAll(eventosFiltrados);
    }

    @FXML
    void iniciarSesion(ActionEvent event) {
        String correo = txtCorreo.getText();
        String contraseña = txtContraseña.getText();
        if (correo.equals("admin@unieventos.com") && contraseña.equals("admin123")) {
            uniEventos.loadStage("/ventanas/admin.fxml", event);
        } else {
            if (uniEventos.verificarCredenciales(correo, contraseña)) {
                if (!uniEventos.clienteValidado(correo)) {
                    uniEventos.mostrarVentanaCodigoActivacion(correo, (Stage) txtCorreo.getScene().getWindow());
                } else {
                    uniEventos.loadStage("/ventanas/inicio.fxml", event);
                    uniEventos.mostrarMensaje(Alert.AlertType.INFORMATION, "Inicio de sesión exitoso.");
                }
            } else {
                uniEventos.mostrarMensaje(Alert.AlertType.ERROR, "Inicio de sesión fallido. Por favor, verifique sus credenciales.");
            }
        }
    }

    @FXML
    void registrarse(ActionEvent event) {
        uniEventos.loadStage("/ventanas/registrar.fxml", event);
    }
}
