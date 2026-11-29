package modelTest;

import model.*;

import model.exceptions.GiroBluException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EstacaoTest {
    @Test
    public void deveCriarEstacaoValida() {
        Estacao estacao = new Estacao("FURB", 10);

        assertEquals("FURB", estacao.getNome());
        assertEquals(10, estacao.getVagasDisponiveis());
    }

    @Test
    public void deveRejeitarNomeVazio() {
        assertThrows(GiroBluException.class, () -> new Estacao("", 10));
    }

    @Test
    public void deveRejeitarCapacidadeZero() {
        assertThrows(GiroBluException.class, () -> new Estacao("FURB", 0));
    }

    @Test
    public void deveDiminuirVagaAoCadastrarVeiculo() {
        Estacao estacao = new Estacao("FURB", 10);
        new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        assertEquals(9, estacao.getVagasDisponiveis());
    }

    @Test
    public void deveListarSomenteVeiculosDisponiveis() {
        Estacao estacao = new Estacao("FURB", 10);
        new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);
        new BicicletaMecanica("B02", "Caloi", estacao, StatusVeiculo.EM_MANUTENCAO);

        assertEquals(1, estacao.listarVeiculosDisponiveis().size());
    }
}
