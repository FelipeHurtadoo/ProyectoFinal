
import co.edu.uniquindio.uniEventos.model.Localidad;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class LocalidadTest {

    @Test
    public void testBuilder() {
        Localidad localidad = Localidad.builder()
                .precio(50.0f)
                .capacidad(100)
                .nombre("General")
                .build();
        assertNotNull(localidad);
        assertEquals(50.0f, localidad.getPrecio());
        assertEquals(100, localidad.getCapacidad());
        assertEquals("General", localidad.getNombre());
    }

    @Test
    public void testConstructorWithParameters() {
        Localidad localidad = Localidad.builder()
                .precio(50.0f)
                .capacidad(100)
                .nombre("General")
                .build();
        assertNotNull(localidad);
        assertEquals(50.0f, localidad.getPrecio());
        assertEquals(100, localidad.getCapacidad());
        assertEquals("General", localidad.getNombre());
    }
}
