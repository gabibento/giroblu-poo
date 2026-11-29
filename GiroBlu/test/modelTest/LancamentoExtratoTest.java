package modelTest;

import java.time.LocalDateTime;

import model.LancamentoExtrato;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LancamentoExtratoTest {

    @Test
    public void deveIdentificarRecargaComoCredito() {
        LancamentoExtrato lancamento = new LancamentoExtrato(
                LocalDateTime.of(2026, 11, 28, 10, 0), "Recarga", 25.0);

        assertTrue(lancamento.isCredito());
    }

    @Test
    public void deveIdentificarCobrancaDeViagemComoDebito() {
        LancamentoExtrato lancamento = new LancamentoExtrato(
                LocalDateTime.of(2026, 11, 28, 10, 20), "Viagem - Caloi", -4.0);

        assertFalse(lancamento.isCredito());
    }
}

