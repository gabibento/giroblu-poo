package modelTest;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;

import model.exceptions.GiroBluException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ViagemTest {

    @Test
    public void deveCalcularDuracaoEValorDaViagem() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        Estacao destino = sistema.cadastrarEstacao("Centro", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "B01", "FURB", data, hora);
        Viagem viagem = sistema.encerrarViagem(
                "ana@email.com", "Centro", data, hora.plusMinutes(20));

        assertEquals(20, viagem.getDuracaoMinutos());
        assertEquals(4.0, viagem.getValor(), 0.001);
        assertEquals(destino, viagem.getEstacaoDestino());
    }

    @Test
    public void deveRejeitarFimAntesDoInicio() {
        SistemaGiroBlu sistema = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);

        sistema.cadastrarEstacao("FURB", 10);
        sistema.cadastrarEstacao("Centro", 10);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        sistema.cadastrarBicicletaMecanica("B01", "Caloi", "FURB");
        sistema.registrarRecarga("ana@email.com", data, hora, 50.0);

        sistema.iniciarViagem("ana@email.com", "B01", "FURB", data, hora);

        assertThrows(GiroBluException.class,
                () -> sistema.encerrarViagem(
                        "ana@email.com", "Centro", data, hora.minusHours(1)));
    }

    @Test
    public void deveRejeitarUsuarioNulo() {
        Estacao origem = new Estacao("FURB", 10);
        BicicletaMecanica bicicleta = new BicicletaMecanica(
                "B01", "Caloi", origem, StatusVeiculo.DISPONIVEL);

        assertThrows(IllegalArgumentException.class,
                () -> new Viagem(
                        null, bicicleta, origem, LocalDate.now(), LocalTime.NOON));
    }
}