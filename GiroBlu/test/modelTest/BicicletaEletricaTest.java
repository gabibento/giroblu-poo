package modelTest;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BicicletaEletricaTest {
    @Test
    public void deveIniciarComBateriaCheia() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaEletrica bicicleta = new BicicletaEletrica("E01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        assertEquals(100, bicicleta.getBateria());
        assertTrue(bicicleta.podeSerLiberado());
    }

    @Test
    public void deveInformarTipoETaxas() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaEletrica bicicleta = new BicicletaEletrica("E01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        assertEquals("Bicicleta Elétrica", bicicleta.getTipo());
        assertEquals(2.0, bicicleta.getTaxaDesbloqueio(), 0.001);
        assertEquals(0.30, bicicleta.getTaxaMinuto(), 0.001);
    }
}
