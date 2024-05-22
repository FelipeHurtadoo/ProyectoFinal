package co.edu.uniquindio.uniEventos.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@ToString
public class Factura implements Serializable {
    private static final long serialVersionUID = 1L;  // serialVersionUID fijo

    private double valor1;
    private double valor2;
    private LocalDate fecha;
    private String codigoFactura;

    // Constructor existente
    public Factura(double valor1, double valor2) {
        this.valor1 = valor1;
        this.valor2 = valor2;
    }

    // Nuevo constructor
    public Factura(double valor1, double valor2, LocalDate fecha, String codigoFactura) {
        this.valor1 = valor1;
        this.valor2 = valor2;
        this.fecha = fecha;
        this.codigoFactura = codigoFactura;
    }

    @Override
    public String toString() {
        return "Factura{" +
                "valor1=" + valor1 +
                ", valor2=" + valor2 +
                ", fecha=" + fecha +
                ", codigoFactura='" + codigoFactura + '\'' +
                '}';
    }
}

