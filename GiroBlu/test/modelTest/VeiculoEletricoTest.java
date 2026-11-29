package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;

import model.exceptions.GiroBluException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VeiculoEletricoTest {

    @Test
    public void deveConsumirBateriaAoFinalizarUso() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        BicicletaEletrica bicicleta = (BicicletaEletrica)
                sistema.cadastrarBicicletaEletrica("E01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "E01", "FURB", data, hora);
        sistema.encerrarViagem("ana@email.com", "FURB", data, hora.plusMinutes(20));

        assertEquals(80, bicicleta.getBateria());
    }

    @Test
    public void naoDeveLiberarComMenosDeVintePorCento() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        BicicletaEletrica bicicleta = (BicicletaEletrica)
                sistema.cadastrarBicicletaEletrica("E01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "E01", "FURB", data, hora);
        sistema.encerrarViagem("ana@email.com", "FURB", data, hora.plusMinutes(81));

        assertEquals(19, bicicleta.getBateria());
        assertFalse(bicicleta.podeSerLiberado());
    }

    @Test
    public void deveRecarregarBateriaParada() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        BicicletaEletrica bicicleta = (BicicletaEletrica)
                sistema.cadastrarBicicletaEletrica("E01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "E01", "FURB", data, hora);
        sistema.encerrarViagem("ana@email.com", "FURB", data, hora.plusMinutes(20));
        sistema.recarregarBateria("E01");

        assertEquals(100, bicicleta.getBateria());
    }

    @Test
    public void deveRejeitarRecargaDuranteUso() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        sistema.cadastrarBicicletaEletrica("E01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "E01", "FURB", data, hora);

        assertThrows(GiroBluException.class,
                () -> sistema.recarregarBateria("E01"));
    }

    @Test
    public void deveSobrescreverDescricaoComNivelDeBateria() {
        Estacao estacao = new Estacao("FURB", 10);
        Veiculo veiculo = new BicicletaEletrica("E01", "Caloi", estacao, StatusVeiculo.DISPONIVEL);

        String descricao = veiculo.descricao();

        assertEquals("Código: E01 | Tipo: Bicicleta Elétrica | Modelo: Caloi | Bateria: 100%", descricao);
        assertTrue(descricao.contains("Bateria: 100%"));
    }
}
