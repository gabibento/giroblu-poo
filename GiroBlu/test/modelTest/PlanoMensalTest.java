package modelTest;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlanoMensalTest {
    @Test
    public void naoDeveCobrarViagemDeAteQuinzeMinutos() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);
        PlanoMensal plano = new PlanoMensal();

        assertEquals(0.0, plano.calcularValorViagem(bicicleta, 15), 0.001);
    }

    @Test
    public void deveCobrarApenasMinutosAcimaDeQuinze() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);
        PlanoMensal plano = new PlanoMensal();

        assertEquals(0.75, plano.calcularValorViagem(bicicleta, 20), 0.001);
    }

    @Test
    public void deveConverterPlanoMensalParaTexto() {
        assertEquals("Mensal", new PlanoMensal().toString());
    }
}
