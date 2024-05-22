package co.edu.uniquindio.uniEventos.controladores;

import co.edu.uniquindio.uniEventos.model.UniEventos;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VentanaCodigoActivacionControlador {

    @FXML
    private Label lblCorreo;

    @FXML
    private TextField txtCodigo;

    @FXML
    private Button btnAceptar;

    private String correo;

    private UniEventos uniEventos = UniEventos.getInstance();

    public void setCorreo(String correo) {
        this.correo = correo;
        lblCorreo.setText(correo); // Mostrar el correo en la ventana
    }

    @FXML
    void aceptar(ActionEvent event) {
        String codigo = txtCodigo.getText();
        uniEventos.verificarCodigoActivacion(correo, codigo);

        // Cerrar la ventana emergente
        Stage stage = (Stage) btnAceptar.getScene().getWindow();
        stage.close();
    }
}

