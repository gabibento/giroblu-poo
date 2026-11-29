package modelTest;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlanoAvulsoTest {
    @Test
    public void deveCobrarTaxaDeDesbloqueioEMinutos() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);
        PlanoAvulso plano = new PlanoAvulso();

        double valor = plano.calcularValorViagem(bicicleta, 20);

        assertEquals(4.0, valor, 0.001);
    }

    @Test
    public void deveInformarNomeDoPlano() {
        PlanoAvulso plano = new PlanoAvulso();

        assertEquals("Avulso", plano.getNome());
    }

    @Test
    public void deveConverterPlanoAvulsoParaTexto() {
        assertEquals("Avulso", new PlanoAvulso().toString());
    }
}
