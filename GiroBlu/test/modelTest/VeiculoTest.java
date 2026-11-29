package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;

import model.exceptions.GiroBluException;
import model.exceptions.VeiculoIndisponivelException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class VeiculoTest {

    @Test
    public void deveRejeitarCodigoVazio() {
        Estacao estacao = new Estacao("FURB", 10);

        assertThrows(GiroBluException.class,
                () -> new BicicletaMecanica(
                        "", "Caloi", estacao, StatusVeiculo.DISPONIVEL));
    }

    @Test
    public void deveLiberarVeiculoDisponivel() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        BicicletaMecanica bicicleta = (BicicletaMecanica)
                sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "B01", "FURB", data, hora);

        assertEquals(StatusVeiculo.EM_USO, bicicleta.getStatus());
    }

    @Test
    public void deveRejeitarLiberacaoEmManutencao() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);
        sistema.enviarParaManutencao("B01");

        assertThrows(VeiculoIndisponivelException.class,
                () -> sistema.iniciarViagem(
                        "ana@email.com", "B01", "FURB", data, hora));
    }

    @Test
    public void deveEnviarEDevolverDaManutencao() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();

        sistema.cadastrarEstacao("FURB", 10);
        BicicletaMecanica bicicleta = (BicicletaMecanica)
                sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");

        sistema.enviarParaManutencao("B01");
        assertEquals(StatusVeiculo.EM_MANUTENCAO, bicicleta.getStatus());

        sistema.devolverManutencao("B01");
        assertEquals(StatusVeiculo.DISPONIVEL, bicicleta.getStatus());
    }

    @Test
    public void deveDescreverVeiculoMecanico() {
        Estacao estacao = new Estacao("FURB", 10);
        Veiculo bicicleta = new BicicletaMecanica("B01", "Caloi City", estacao, StatusVeiculo.DISPONIVEL);

        assertEquals("Código: B01 | Tipo: Bicicleta Mecânica | Modelo: Caloi City", bicicleta.descricao());
    }

    @Test
    public void deveRejeitarRecargaDeVeiculoSemBateria() {
        Estacao estacao = new Estacao("FURB", 10);
        Veiculo bicicleta = new BicicletaMecanica("B01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        assertThrows(GiroBluException.class, bicicleta::recarregarBateria);
    }
}
