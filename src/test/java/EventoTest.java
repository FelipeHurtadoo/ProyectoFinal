import co.edu.uniquindio.uniEventos.model.Evento;
import co.edu.uniquindio.uniEventos.model.Tipo;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EventoTest {

    @Test
    public void testConstructorAndGetters() {
        // Arrange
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

        // Assert
        assertNotNull(evento);
        assertEquals("Nombre Evento", evento.getNombre());
        assertEquals("Ciudad Evento", evento.getCiudad());
        assertEquals("Descripción del evento", evento.getDescripcion());
        assertEquals("Dirección del evento", evento.getDireccion());
        assertEquals("imagen.jpg", evento.getImagen());
        assertEquals(Tipo.CONCIERTO, evento.getTipo());
        assertEquals(LocalDate.now(), evento.getFecha());
        assertNotNull(evento.getLocalidad());
        assertEquals(0, evento.getLocalidad().size());
    }
}
