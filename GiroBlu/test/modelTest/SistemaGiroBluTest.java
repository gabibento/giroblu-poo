package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import model.exceptions.GiroBluException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class SistemaGiroBluTest {
    private SistemaGiroBlu sistema;

    @BeforeEach
    public void prepararSistema() {
        sistema = new SistemaGiroBlu();
        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
    }

    @Test
    public void deveCadastrarEstacao() {
        sistema.cadastrarEstacao("Centro", 15);

        assertEquals(2, sistema.listarEstacoes().size());
    }

    @Test
    public void deveRejeitarEstacaoDuplicada() {
        assertThrows(GiroBluException.class, () -> sistema.cadastrarEstacao("FURB", 10));
    }

    @Test
    public void deveCadastrarBicicletaMecanica() {
        Veiculo bicicleta = sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");

        assertTrue(bicicleta instanceof BicicletaMecanica);
        assertEquals(1, sistema.listarVeiculos().size());
    }

    @Test
    public void deveRegistrarRecarga() {
        sistema.registrarRecarga("ana@email.com", LocalDate.of(2026, 11, 28), LocalTime.of(10, 0), 50.0);

        assertEquals(50.0, sistema.buscarUsuario("ana@email.com").getCarteiraCreditos().getSaldo(), 0.001);
    }

    @Test
    public void deveIniciarViagem() {
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", LocalDate.of(2026, 11, 28), LocalTime.of(10, 0), 50.0);

        sistema.iniciarViagem("ana@email.com", "B01", "FURB", LocalDate.of(2026, 11, 28), LocalTime.of(10, 0));

        assertNotNull(sistema.buscarUsuario("ana@email.com").getViagemAndamento());
    }

    @Test
    public void deveCadastrarVeiculosEletricosEUsuario() {
        Veiculo bicicleta = sistema.cadastrarBicicletaEletrica("E01", "Caloi E", "FURB");
        Veiculo patinete = sistema.cadastrarPatineteEletrico("P01", "Xiaomi", "FURB");
        Usuario bruno = sistema.cadastrarUsuario("Bruno", "bruno@email.com", new PlanoMensal());

        assertInstanceOf(BicicletaEletrica.class, bicicleta);
        assertInstanceOf(PatineteEletrico.class, patinete);
        assertEquals("Bruno", bruno.getNome());
        assertEquals(2, sistema.listarVeiculos().size());
        assertEquals(2, sistema.listarUsuarios().size());
    }

    @Test
    public void deveRejeitarCadastrosDuplicadosDeUsuarioEVeiculo() {
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");

        assertThrows(GiroBluException.class,
                () -> sistema.cadastrarUsuario("Outra Ana", "ana@email.com", new PlanoAvulso()));
        assertThrows(GiroBluException.class,
                () -> sistema.cadastrarPatineteEletrico("B01", "Xiaomi", "FURB"));
    }

    @Test
    public void deveBuscarObjetosExistentesERejeitarInexistentes() {
        Estacao estacao = sistema.buscarEstacao("furb");
        Veiculo veiculo = sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");

        assertSame(estacao, sistema.buscarEstacao("FURB"));
        assertSame(veiculo, sistema.buscarVeiculo("B01"));
        assertSame(sistema.listarUsuarios().get(0), sistema.buscarUsuario("ana@email.com"));
        assertThrows(GiroBluException.class, () -> sistema.buscarEstacao("Inexistente"));
        assertThrows(GiroBluException.class, () -> sistema.buscarVeiculo("X99"));
        assertThrows(GiroBluException.class, () -> sistema.buscarUsuario("x@email.com"));
    }

    @Test
    public void deveListarColecoesVaziasEComElementos() {
        SistemaGiroBlu vazio = new SistemaGiroBlu();
        assertTrue(vazio.listarEstacoes().isEmpty());
        assertTrue(vazio.listarVeiculos().isEmpty());
        assertTrue(vazio.listarUsuarios().isEmpty());

        Veiculo bicicleta = sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        assertEquals(1, sistema.listarEstacoes().size());
        assertEquals(java.util.List.of(bicicleta), sistema.listarVeiculos());
        assertEquals("Ana", sistema.listarUsuarios().get(0).getNome());
    }

    @Test
    public void deveEncerrarViagemEAtualizarEstadoDoSistema() {
        sistema.cadastrarEstacao("Centro", 10);
        Veiculo bicicleta = sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", LocalDate.of(2026, 11, 28), LocalTime.of(9, 0), 20.0);
        sistema.iniciarViagem("ana@email.com", "B01", "FURB", LocalDate.of(2026, 11, 28), LocalTime.of(10, 0));

        Viagem viagem = sistema.encerrarViagem("ana@email.com", "Centro", LocalDate.of(2026, 11, 28), LocalTime.of(10, 20));
        Usuario usuario = sistema.buscarUsuario("ana@email.com");

        assertEquals(20, viagem.getDuracaoMinutos());
        assertEquals(4.0, viagem.getValor(), 0.001);
        assertEquals(16.0, usuario.getCarteiraCreditos().getSaldo(), 0.001);
        assertEquals(StatusVeiculo.DISPONIVEL, bicicleta.getStatus());
        assertEquals("Centro", bicicleta.getEstacao().getNome());
        assertNull(usuario.getViagemAndamento());
        assertEquals(java.util.List.of(viagem), usuario.getViagensConcluidas());
    }

    @Test
    public void deveControlarManutencaoEBateriaPeloSistema() {
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        BicicletaEletrica eletrica = (BicicletaEletrica) sistema.cadastrarBicicletaEletrica("E01", "Caloi E", "FURB");

        sistema.enviarParaManutencao("B01");
        assertEquals(StatusVeiculo.EM_MANUTENCAO, sistema.buscarVeiculo("B01").getStatus());
        assertThrows(GiroBluException.class, () -> sistema.enviarParaManutencao("B01"));
        sistema.devolverManutencao("B01");
        assertEquals(StatusVeiculo.DISPONIVEL, sistema.buscarVeiculo("B01").getStatus());
        assertThrows(GiroBluException.class, () -> sistema.devolverManutencao("B01"));
        sistema.recarregarBateria("E01");
        assertEquals(100, eletrica.getBateria());
        assertThrows(GiroBluException.class, () -> sistema.recarregarBateria("B01"));
    }

    @Test
    public void deveConsultarApenasVeiculosDisponiveis() {
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.cadastrarBicicletaMecanica("B02", "Caloi Sport", "FURB");
        sistema.enviarParaManutencao("B02");

        java.util.List<Veiculo> disponiveis = sistema.consultarVeiculosDisponiveis("FURB");

        assertEquals(1, disponiveis.size());
        assertEquals("B01", disponiveis.get(0).getCodigo());
        assertFalse(disponiveis.stream().anyMatch(v -> v.getCodigo().equals("B02")));
    }

    @Test
    public void deveGerarExtratoDoUsuarioPeloSistema() {
        sistema.registrarRecarga("ana@email.com", LocalDate.of(2026, 11, 28), LocalTime.of(10, 0), 15.0);

        java.util.List<LancamentoExtrato> extrato = sistema.gerarExtrato("ana@email.com");

        assertEquals(1, extrato.size());
        assertTrue(extrato.get(0).isCredito());
        assertEquals(15.0, extrato.get(0).getSaldoAcumulado(), 0.001);
    }

    @Test
    public void deveConsiderarSomenteViagensNoPeriodoDoFaturamento() {
        sistema.cadastrarEstacao("Centro", 10);
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", LocalDate.of(2026, 11, 28), LocalTime.of(9, 0), 30.0);
        sistema.iniciarViagem("ana@email.com", "B01", "FURB", LocalDate.of(2026, 11, 28), LocalTime.of(10, 0));
        sistema.encerrarViagem("ana@email.com", "Centro", LocalDate.of(2026, 11, 28), LocalTime.of(10, 20));
        sistema.iniciarViagem("ana@email.com", "B01", "Centro", LocalDate.of(2026, 12, 1), LocalTime.of(10, 0));
        sistema.encerrarViagem("ana@email.com", "FURB", LocalDate.of(2026, 12, 1), LocalTime.of(10, 20));

        Faturamento faturamento = sistema.consultarFaturamento(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(1, faturamento.getQuantidadeTotal());
        assertEquals(4.0, faturamento.getValorTotal(), 0.001);
        assertEquals(1, faturamento.getQuantidadePorTipo().get("Bicicleta Mecânica"));
    }
}
