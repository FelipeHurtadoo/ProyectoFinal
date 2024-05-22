package co.edu.uniquindio.uniEventos.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
public class Compra implements Serializable {

    private static final long serialVersionUID = 1L;  // serialVersionUID fijo

    private Cliente cliente;
    private Evento evento;
    private int cantidad;
    private Localidad localidad;
    private Cupon cupon;
    private Factura factura;
}
