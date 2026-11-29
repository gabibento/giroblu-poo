package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import model.exceptions.GiroBluException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RecargaTest {
    @Test
    public void deveCriarRecargaValida() {
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);
        Recarga recarga = new Recarga(data, hora, 50.0);

        assertEquals(50.0, recarga.getValor(), 0.001);
        assertEquals(data, recarga.getData());
        assertEquals(hora, recarga.getHora());
    }

    @Test
    public void deveRejeitarValorZero() {
        assertThrows(GiroBluException.class, () -> new Recarga(LocalDate.of(2026, 11, 28), LocalTime.NOON, 0));
    }

    @Test
    public void deveRejeitarValorNegativo() {
        assertThrows(GiroBluException.class,
                () -> new Recarga(LocalDate.of(2026, 11, 28), LocalTime.NOON, -0.01));
    }

    @Test
    public void deveRejeitarNaN() {
        LocalDate data = LocalDate.of(2026, 11, 28);

        assertThrows(GiroBluException.class, () -> new Recarga(data, LocalTime.NOON, Double.NaN));
    }

    @Test
    public void deveRejeitarInfinitoPositivo() {
        LocalDate data = LocalDate.of(2026, 11, 28);

        assertThrows(GiroBluException.class, () -> new Recarga(data, LocalTime.NOON, Double.POSITIVE_INFINITY));
    }

    @Test
    public void deveRejeitarInfinitoNegativo() {
        LocalDate data = LocalDate.of(2026, 11, 28);

        assertThrows(GiroBluException.class, () -> new Recarga(data, LocalTime.NOON, Double.NEGATIVE_INFINITY));
    }

    @Test
    public void deveRejeitarDataOuHoraNula() {
        assertThrows(GiroBluException.class, () -> new Recarga(null, LocalTime.NOON, 10));
        assertThrows(GiroBluException.class, () -> new Recarga(LocalDate.of(2026, 11, 28), null, 10));
    }
}
