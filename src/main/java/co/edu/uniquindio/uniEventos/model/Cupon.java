package co.edu.uniquindio.uniEventos.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@ToString
public class Cupon implements Serializable {

    private static final long serialVersionUID = 1L;  // serialVersionUID fijo

    private String codigo;
    private LocalDate fechaInicio, fechaFin;
    private float porcentaje;

}
