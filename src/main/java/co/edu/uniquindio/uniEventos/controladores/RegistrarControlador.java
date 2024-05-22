package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.Cliente;
import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class RegistrarControlador {

    @FXML
    private TextField txtCedula;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtNumero;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtContraseña;

    private UniEventos uniEventos = UniEventos.getInstance();

    @FXML
    private void registrarUsuario() {
        try {
            Cliente cliente = Cliente.builder()
                    .cédula(txtCedula.getText())
                    .nombre(txtNombre.getText())
                    .numero(txtNumero.getText())
                    .email(txtEmail.getText())
                    .contraseña(txtContraseña.getText())
                    .build();

            boolean registrado = uniEventos.registrarCliente(cliente);
            if (registrado) {
                mostrarMensaje("Registro exitoso", "El usuario ha sido registrado exitosamente.", Alert.AlertType.INFORMATION);
            }
        } catch (Exception e) {
            mostrarMensaje("Error en el registro", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void volverAtras(ActionEvent event) {
        uniEventos.loadStage("/ventanas/login.fxml", event);
    }

    private void mostrarMensaje(String titulo, String contenido, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}
