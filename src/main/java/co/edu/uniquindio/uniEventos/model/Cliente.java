package co.edu.uniquindio.uniEventos.model;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;  // serialVersionUID fijo

    private String cédula, nombre, numero, email, contraseña, codigoActivacion;

    private boolean validado;

    private boolean primerCompraRealizada;

    private boolean primerRegistroRealizado;

    public boolean isValidado() {
        return validado;
    }

    public void setValidado(boolean validado) {
        this.validado = validado;
    }

    public boolean isPrimerCompraRealizada() {
        return primerCompraRealizada;
    }

    public void setPrimerCompraRealizada(boolean primerCompraRealizada) {
        this.primerCompraRealizada = primerCompraRealizada;
    }

    public boolean isPrimerRegistroRealizado() {
        return primerRegistroRealizado;
    }

    public void setPrimerRegistroRealizado(boolean primerRegistroRealizado) {
        this.primerRegistroRealizado = primerRegistroRealizado;
    }
}
