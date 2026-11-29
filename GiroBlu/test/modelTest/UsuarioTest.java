package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import model.exceptions.GiroBluException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsuarioTest {
    private Usuario usuario;
    private Estacao origem;
    private Estacao destino;
    private BicicletaMecanica bicicleta;
    private LocalDate data;
    private LocalTime hora;

    @BeforeEach
    public void prepararUsuario() {
        usuario = new Usuario("Ana", "ana@email.com", new PlanoAvulso());
        origem = new Estacao("FURB", 10);
        destino = new Estacao("Centro", 10);
        bicicleta = new BicicletaMecanica("B01", "Caloi", origem, StatusVeiculo.DISPONIVEL);
        data = LocalDate.of(2026, 11, 28);
        hora = LocalTime.of(10, 0);
    }

    @Test
    public void deveRejeitarNomeVazio() {
        assertThrows(GiroBluException.class, () -> new Usuario("", "ana@email.com", new PlanoAvulso()));
    }

    @Test
    public void deveRejeitarEmailOuPlanoAusentes() {
        assertThrows(GiroBluException.class, () -> new Usuario("Ana", "", new PlanoAvulso()));
        assertThrows(GiroBluException.class, () -> new Usuario("Ana", "ana@email.com", null));
    }

    @Test
    public void deveIniciarViagemComSaldoSuficiente() {
        usuario.getCarteiraCreditos().adicionarRecarga(new Recarga(data, hora, 50.0));

        usuario.iniciarViagem(bicicleta, origem, data, hora);

        assertNotNull(usuario.getViagemAndamento());
        assertEquals(StatusVeiculo.EM_USO, bicicleta.getStatus());
    }

    @Test
    public void deveRejeitarViagemComSaldoInsuficiente() {
        usuario.getCarteiraCreditos().adicionarRecarga(new Recarga(data, hora, 4.99));

        assertThrows(GiroBluException.class, () -> usuario.iniciarViagem(bicicleta, origem, data, hora));
    }

    @Test
    public void deveEncerrarViagem() {
        usuario.getCarteiraCreditos().adicionarRecarga(new Recarga(data, hora, 50.0));
        usuario.iniciarViagem(bicicleta, origem, data, hora);

        Viagem viagem = usuario.encerrarViagem(destino, data, hora.plusMinutes(20));

        assertNull(usuario.getViagemAndamento());
        assertEquals(1, usuario.getViagensConcluidas().size());
        assertEquals(4.0, viagem.getValor(), 0.001);
    }

    @Test
    public void deveRejeitarEncerramentoSemViagem() {
        assertThrows(GiroBluException.class, () -> usuario.encerrarViagem(destino, data, hora));
    }

    @Test
    public void deveGerarExtratoVazio() {
        assertTrue(usuario.gerarExtrato().isEmpty());
    }

    @Test
    public void deveGerarExtratoComRecargaEViagemEmOrdemCronologica() {
        usuario.getCarteiraCreditos().adicionarRecarga(new Recarga(data, LocalTime.of(9, 0), 20.0));
        usuario.getCarteiraCreditos().adicionarRecarga(new Recarga(data, LocalTime.of(8, 0), 10.0));
        usuario.iniciarViagem(bicicleta, origem, data, hora);
        usuario.encerrarViagem(destino, data, hora.plusMinutes(20));

        java.util.List<LancamentoExtrato> extrato = usuario.gerarExtrato();

        assertEquals(3, extrato.size());
        assertEquals(LocalTime.of(8, 0), extrato.get(0).getDataHora().toLocalTime());
        assertEquals(10.0, extrato.get(0).getValor(), 0.001);
        assertEquals(30.0, extrato.get(1).getSaldoAcumulado(), 0.001);
        assertEquals(-4.0, extrato.get(2).getValor(), 0.001);
        assertEquals(26.0, extrato.get(2).getSaldoAcumulado(), 0.001);
        assertEquals(26.0, usuario.getCarteiraCreditos().getSaldo(), 0.001);
    }
}
