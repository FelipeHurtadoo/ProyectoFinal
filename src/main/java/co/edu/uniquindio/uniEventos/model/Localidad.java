package co.edu.uniquindio.uniEventos.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
@Builder
@Getter
@Setter
@ToString
public class Localidad implements Serializable {

    private static final long serialVersionUID = 1L;  // serialVersionUID fijo

    private float precio;
    private int capacidad;
    private String nombre;
}
