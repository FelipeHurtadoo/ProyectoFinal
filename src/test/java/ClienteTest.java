

import co.edu.uniquindio.uniEventos.model.Cliente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ClienteTest {

    @Test
    public void testBuilder() {
        Cliente cliente = Cliente.builder()
                .cédula("123456789")
                .nombre("Juan")
                .numero("1234567890")
                .email("juan@example.com")
                .contraseña("password")
                .codigoActivacion("ABC123")
                .validado(true)
                .primerCompraRealizada(true)
                .primerRegistroRealizado(true)
                .build();

        assertNotNull(cliente);
        assertEquals("123456789", cliente.getCédula());
        assertEquals("Juan", cliente.getNombre());
        assertEquals("1234567890", cliente.getNumero());
        assertEquals("juan@example.com", cliente.getEmail());
        assertEquals("password", cliente.getContraseña());
        assertEquals("ABC123", cliente.getCodigoActivacion());
        assertEquals(true, cliente.isValidado());
        assertEquals(true, cliente.isPrimerCompraRealizada());
        assertEquals(true, cliente.isPrimerRegistroRealizado());
    }

    @Test
    public void testConstructorWithParameters() {

        Cliente cliente = Cliente.builder()
                .cédula("123456789")
                .nombre("Juan")
                .numero("1234567890")
                .email("juan@example.com")
                .contraseña("password")
                .codigoActivacion("ABC123")
                .validado(true)
                .primerCompraRealizada(true)
                .primerRegistroRealizado(true)
                .build();

        assertNotNull(cliente);
        assertEquals("123456789", cliente.getCédula());
        assertEquals("Juan", cliente.getNombre());
        assertEquals("1234567890", cliente.getNumero());
        assertEquals("juan@example.com", cliente.getEmail());
        assertEquals("password", cliente.getContraseña());
        assertEquals("ABC123", cliente.getCodigoActivacion());
        assertEquals(true, cliente.isValidado());
        assertEquals(true, cliente.isPrimerCompraRealizada());
        assertEquals(true, cliente.isPrimerRegistroRealizado());
    }
}
