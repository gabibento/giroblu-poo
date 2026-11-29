package modelTest;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BicicletaMecanicaTest {
    @Test
    public void deveInformarTipoETaxas() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        assertEquals("Bicicleta Mecânica", bicicleta.getTipo());
        assertEquals(1.0, bicicleta.getTaxaDesbloqueio(), 0.001);
        assertEquals(0.15, bicicleta.getTaxaMinuto(), 0.001);
    }

    @Test
    public void devePoderSerLiberadaQuandoDisponivel() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        assertTrue(bicicleta.podeSerLiberado());
    }
}
