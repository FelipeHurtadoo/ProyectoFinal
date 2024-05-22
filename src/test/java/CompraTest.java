import co.edu.uniquindio.uniEventos.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CompraTest {

    @Test
    public void testConstructorAndGetters() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .cédula("123456789")
                .nombre("Nombre Cliente")
                .numero("1234567890")
                .email("cliente@example.com")
                .contraseña("contraseña")
                .codigoActivacion("abc123")
                .validado(true)
                .primerCompraRealizada(true)
                .primerRegistroRealizado(true)
                .build();

        Evento evento = Evento.builder()
                .nombre("Nombre Evento")
                .ciudad("Ciudad Evento")
                .descripcion("Descripción del evento")
                .direccion("Dirección del evento")
                .imagen("imagen.jpg")
                .tipo(Tipo.CONCIERTO)
                .fecha(LocalDate.now())
                .localidad(new ArrayList<>())
                .build();

        Localidad localidad = Localidad.builder()
                .precio(50.0f)
                .capacidad(100)
                .nombre("Localidad 1")
                .build();

        Cupon cupon = Cupon.builder()
                .codigo("ABC123")
                .fechaInicio(LocalDate.now())
                .fechaFin(LocalDate.now().plusDays(30))
                .porcentaje(10.0f)
                .build();

        Factura factura = Factura.builder()
                .valor1(100.0)
                .valor2(150.0)
                .fecha(LocalDate.now())
                .codigoFactura(UUID.randomUUID().toString())
                .build();

        // Act
        Compra compra = Compra.builder()
                .cliente(cliente)
                .evento(evento)
                .cantidad(2)
                .localidad(localidad)
                .cupon(cupon)
                .factura(factura)
                .build();

        // Assert
        assertNotNull(compra);
        assertEquals(cliente, compra.getCliente());
        assertEquals(evento, compra.getEvento());
        assertEquals(2, compra.getCantidad());
        assertEquals(localidad, compra.getLocalidad());
        assertEquals(cupon, compra.getCupon());
        assertEquals(factura, compra.getFactura());
    }
}
