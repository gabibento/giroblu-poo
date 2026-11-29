package modelTest;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PatineteEletricoTest {
    @Test
    public void deveInformarTipoETaxas() {
        Estacao estacao = new Estacao("FURB", 10);
        PatineteEletrico patinete = new PatineteEletrico("P01", "Xiaomi", estacao, StatusVeiculo.DISPONIVEL);

        assertEquals("Patinete Elétrico", patinete.getTipo());
        assertEquals(3.0, patinete.getTaxaDesbloqueio(), 0.001);
        assertEquals(0.40, patinete.getTaxaMinuto(), 0.001);
    }
}
