package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import model.exceptions.GiroBluException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CarteiraCreditosTest {
    @Test
    public void deveIniciarComSaldoZero() {
        CarteiraCreditos carteira = new CarteiraCreditos();

        assertEquals(0.0, carteira.getSaldo(), 0.001);
    }

    @Test
    public void deveSomarValorDaRecarga() {
        CarteiraCreditos carteira = new CarteiraCreditos();
        Recarga recarga = new Recarga(LocalDate.of(2026, 11, 28), LocalTime.of(10, 0), 50.0);

        carteira.adicionarRecarga(recarga);

        assertEquals(50.0, carteira.getSaldo(), 0.001);
    }

    @Test
    public void deveRejeitarRecargaNula() {
        CarteiraCreditos carteira = new CarteiraCreditos();

        assertThrows(GiroBluException.class, () -> carteira.adicionarRecarga(null));
    }

    @Test
    public void deveGerarExtratoDaRecarga() {
        CarteiraCreditos carteira = new CarteiraCreditos();
        carteira.adicionarRecarga(new Recarga(LocalDate.of(2026, 11, 28), LocalTime.of(10, 0), 50.0));

        LancamentoExtrato item = carteira.gerarExtrato(java.util.List.of()).get(0);

        assertEquals("Recarga", item.getDescricao());
        assertEquals(50.0, item.getValor(), 0.001);
    }

    @Test
    public void deveGerarExtratoVazioSemMovimentacoes() {
        CarteiraCreditos carteira = new CarteiraCreditos();

        assertTrue(carteira.gerarExtrato(java.util.List.of()).isEmpty());
        assertEquals(0.0, carteira.getSaldo(), 0.001);
    }

    @Test
    public void deveOrdenarExtratoECalcularSaldosComRecargasEViagem() {
        LocalDate data = LocalDate.of(2026, 11, 28);
        CarteiraCreditos carteira = new CarteiraCreditos();
        carteira.adicionarRecarga(new Recarga(data, LocalTime.of(11, 0), 30.0));
        carteira.adicionarRecarga(new Recarga(data, LocalTime.of(9, 0), 10.0));

        Usuario usuario = new Usuario("Ana", "ana@email.com", new PlanoAvulso());
        Estacao origem = new Estacao("Origem", 3);
        Estacao destino = new Estacao("Destino", 3);
        BicicletaMecanica bicicleta = new BicicletaMecanica("B01", "Caloi", origem, StatusVeiculo.DISPONIVEL);
        usuario.getCarteiraCreditos().adicionarRecarga(new Recarga(data, LocalTime.of(8, 0), 10.0));
        usuario.iniciarViagem(bicicleta, origem, data, LocalTime.of(10, 0));
        Viagem viagem = usuario.encerrarViagem(destino, data, LocalTime.of(10, 20));

        java.util.List<LancamentoExtrato> extrato = carteira.gerarExtrato(java.util.List.of());
        java.util.List<LancamentoExtrato> extratoComViagem = usuario.gerarExtrato();

        assertEquals(LocalTime.of(9, 0), extrato.get(0).getDataHora().toLocalTime());
        assertEquals(10.0, extrato.get(0).getSaldoAcumulado(), 0.001);
        assertTrue(extrato.get(0).isCredito());
        assertEquals(LocalTime.of(11, 0), extrato.get(1).getDataHora().toLocalTime());
        assertEquals(40.0, extrato.get(1).getSaldoAcumulado(), 0.001);
        assertEquals(10.0, extratoComViagem.get(0).getValor(), 0.001);
        assertEquals(-4.0, extratoComViagem.get(1).getValor(), 0.001);
        assertFalse(extratoComViagem.get(1).isCredito());
        assertEquals(6.0, extratoComViagem.get(1).getSaldoAcumulado(), 0.001);
        assertEquals(6.0, usuario.getCarteiraCreditos().getSaldo(), 0.001);
        assertEquals(4.0, viagem.getValor(), 0.001);
    }
}
