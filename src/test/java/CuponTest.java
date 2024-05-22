import co.edu.uniquindio.uniEventos.model.Cupon;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CuponTest {

    @Test
    public void testConstructorAndGetters() {
        // Arrange
        Cupon cupon = Cupon.builder()
                .codigo("ABC123")
                .fechaInicio(LocalDate.now())
                .fechaFin(LocalDate.now().plusDays(30))
                .porcentaje(10.0f)
                .build();

        // Assert
        assertNotNull(cupon);
        assertEquals("ABC123", cupon.getCodigo());
        assertEquals(LocalDate.now(), cupon.getFechaInicio());
        assertEquals(LocalDate.now().plusDays(30), cupon.getFechaFin());
        assertEquals(10.0f, cupon.getPorcentaje());
    }
}
