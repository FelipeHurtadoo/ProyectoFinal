package co.edu.uniquindio.uniEventos.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

@Builder
@Setter
@Getter
@ToString
public class Evento implements Serializable {

    private static final long serialVersionUID = 1L;  // serialVersionUID fijo
    private String nombre, ciudad, descripcion, direccion, imagen;
    private Tipo tipo;
    private LocalDate fecha;
    private ArrayList<Localidad> localidad;
}
