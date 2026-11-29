package modelTest;

import model.*;
import model.exceptions.GiroBluException;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FaturamentoTest {

    @Test
    public void deveCriarFaturamentoComPeriodoValido() {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 30);

        Faturamento faturamento = new Faturamento(inicio, fim);

        assertEquals(inicio, faturamento.getInicio());
        assertEquals(fim, faturamento.getFim());
        assertEquals(0, faturamento.getQuantidadeTotal());
    }

    @Test
    public void deveRejeitarPeriodoInvalido() {
        assertThrows(GiroBluException.class,
                () -> new Faturamento(
                        LocalDate.of(2026, 11, 30),
                        LocalDate.of(2026, 11, 1)));
    }

    @Test
    public void deveSomarViagemDoPeriodo() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "B01", "FURB", data, hora);
        sistema.encerrarViagem("ana@email.com", "FURB", data, hora.plusMinutes(20));

        Faturamento faturamento = sistema.consultarFaturamento(data, data);

        assertEquals(1, faturamento.getQuantidadeTotal());
        assertEquals(4.0, faturamento.getValorTotal(), 0.001);
        assertEquals(1, faturamento.getQuantidadePorTipo().get("Bicicleta Mecânica"));
        assertEquals(4.0, faturamento.getValorPorTipo().get("Bicicleta Mecânica"), 0.001);
    }
}
