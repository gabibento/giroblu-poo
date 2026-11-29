package modelTest;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlanoUniversitarioTest {
    @Test
    public void deveAplicarDescontoNaBicicleta() {
        Estacao estacao = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);
        PlanoUniversitario plano = new PlanoUniversitario();

        assertEquals(2.0, plano.calcularValorViagem(bicicleta, 20), 0.001);
    }

    @Test
    public void deveInformarNomeDoPlano() {
        PlanoUniversitario plano = new PlanoUniversitario();

        assertEquals("Universitário", plano.getNome());
    }

    @Test
    public void deveConverterPlanoUniversitarioParaTexto() {
        assertEquals("Universitário", new PlanoUniversitario().toString());
    }
}
