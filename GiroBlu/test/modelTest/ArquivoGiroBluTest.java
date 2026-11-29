package modelTest;

import model.*;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ArquivoGiroBluTest {
    @Test
    public void deveGravarArquivo() throws Exception {
       
        File arquivo = File.createTempFile("giroblu", ".dat");
        ArquivoGiroBlu arquivoGiroBlu = new ArquivoGiroBlu(arquivo.getPath());

        arquivoGiroBlu.gravar(new SistemaGiroBlu());

        assertTrue(arquivo.exists());
        arquivo.delete();
    }

    @Test
    public void deveLerSistemaGravado() throws Exception {
        
        File arquivo = File.createTempFile("giroblu", ".dat");
        SistemaGiroBlu original = new SistemaGiroBlu();
        original.cadastrarEstacao("FURB", 10);
        ArquivoGiroBlu arquivoGiroBlu = new ArquivoGiroBlu(arquivo.getPath());
        arquivoGiroBlu.gravar(original);

        SistemaGiroBlu lido = arquivoGiroBlu.ler();

        assertEquals(1, lido.listarEstacoes().size());
        arquivo.delete();
    }

    @Test
    public void deveManterViagemEmAndamentoAoLerArquivo() throws Exception {
        
        File arquivo = File.createTempFile("giroblu", ".dat");
        SistemaGiroBlu original = new SistemaGiroBlu();
        LocalDate data = LocalDate.of(2026, 11, 28);
        LocalTime hora = LocalTime.of(10, 0);
        
        original.cadastrarEstacao("FURB", 10);
        original.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        original.cadastrarBicicletaEletrica("E01", "Caloi", "FURB");
        original.registrarRecarga("ana@email.com", data, hora, 50.0);
        original.iniciarViagem("ana@email.com", "E01", "FURB", data, hora);
        
        ArquivoGiroBlu arquivoGiroBlu = new ArquivoGiroBlu(arquivo.getPath());

        arquivoGiroBlu.gravar(original);
        SistemaGiroBlu lido = arquivoGiroBlu.ler();

        assertNotNull(lido.buscarUsuario("ana@email.com").getViagemAndamento());
        assertEquals(StatusVeiculo.EM_USO, lido.buscarVeiculo("E01").getStatus());
        arquivo.delete();
    }

    @Test
    public void deveCriarSistemaVazioAoLerArquivoInexistente() throws Exception {
        File diretorio = java.nio.file.Files.createTempDirectory("giroblu").toFile();
        File arquivo = new File(diretorio, "inexistente.dat");

        SistemaGiroBlu sistema = new ArquivoGiroBlu(arquivo.getPath()).ler();

        assertNotNull(sistema);
        assertTrue(sistema.listarEstacoes().isEmpty());
        diretorio.delete();
    }
}
