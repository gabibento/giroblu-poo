package model;

import java.io.Serializable;

import model.exceptions.GiroBluException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Fachada do sistema: guarda estações, veículos e usuários e é a única classe que a tela chama.
 */
public class SistemaGiroBlu implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Estacao> estacoes = new ArrayList<>();
    private List<Veiculo> veiculos = new ArrayList<>();
    private List<Usuario> usuarios = new ArrayList<>();

    // ================= Cadastros =================

    /** Cadastra uma estação. Não aceita nome repetido. */
    public Estacao cadastrarEstacao(String nome, int vagas) {

        for (Estacao e : estacoes) {
            if (e.getNome().equalsIgnoreCase(nome)) {
                throw new GiroBluException("Estação chamada " + nome + " já existente");
            }
        }

        Estacao estacao = new Estacao(nome, vagas);
        estacoes.add(estacao);
        return estacao;
    }

    /** Cadastra uma bicicleta mecânica na estação informada. Não aceita código repetido. */
    public Veiculo cadastrarBicicletaMecanica(String codigo, String modelo, String nomeEstacao) {
        validarCodigoVeiculo(codigo);
        Veiculo bicicletaMecanica = new BicicletaMecanica(codigo, modelo, buscarEstacao(nomeEstacao), StatusVeiculo.DISPONIVEL);
        veiculos.add(bicicletaMecanica);
        return bicicletaMecanica;
    }


    /** Cadastra uma bicicleta elétrica na estação informada. Não aceita código repetido. */
    public Veiculo cadastrarBicicletaEletrica(String codigo, String modelo, String nomeEstacao) {
        validarCodigoVeiculo(codigo);
        Veiculo bicicletaEletrica = new BicicletaEletrica(codigo, modelo, buscarEstacao(nomeEstacao), StatusVeiculo.DISPONIVEL);
        veiculos.add(bicicletaEletrica);
        return bicicletaEletrica;
    }

    /** Cadastra um patinete elétrico na estação informada. Não aceita código repetido. */
    public Veiculo cadastrarPatineteEletrico(String codigo, String modelo, String nomeEstacao) {
        validarCodigoVeiculo(codigo);
        Veiculo patineteEletrico = new PatineteEletrico(codigo, modelo, buscarEstacao(nomeEstacao), StatusVeiculo.DISPONIVEL);
        veiculos.add(patineteEletrico);
        return patineteEletrico;
    }

    private void validarCodigoVeiculo(String codigo) {
        if (buscarVeiculoPorCodigo(codigo) != null) {
            throw new GiroBluException("Veículo de código já cadastrado");
        }
    }

    /** Cadastra um usuário com o plano escolhido. Não aceita e-mail repetido. */
    public Usuario cadastrarUsuario(String nome, String email, Plano plano) {

        if (buscarUsuarioPorEmail(email) != null) {
            throw new GiroBluException("Email já cadastrado");
        }

        Usuario usuario = new Usuario(nome, email, plano);
        usuarios.add(usuario);
        return usuario;
    }

    // ================= Buscas =================

    /** Busca pelo nome, sem diferenciar maiúsculas. Lança GiroBluException se não encontrar. */
    public Estacao buscarEstacao(String nome) {

        for (Estacao e : estacoes) {
            if (e.getNome().equalsIgnoreCase(nome)) {
                return e;
            }
        }
        throw new GiroBluException("Estação não encontrada");
    }

    /** Busca pelo código. Lança GiroBluException se não encontrar. */
    public Veiculo buscarVeiculo(String codigo) {
        Veiculo veiculo = buscarVeiculoPorCodigo(codigo);
        if (veiculo == null) {
            throw new GiroBluException("Veículo não encontrado");
        }
        return veiculo;
    }

    /** Busca pelo e-mail. Lança GiroBluException se não encontrar. */
    public Usuario buscarUsuario(String email) {
        Usuario usuario = buscarUsuarioPorEmail(email);

        if(usuario == null) {
            throw new GiroBluException("Usuário não encontrado");
        }
        return usuario;
    }


    // ================= Listagens =================

    /** @return as estações cadastradas. */
    public List<Estacao> listarEstacoes() {
        return Collections.unmodifiableList(estacoes);
    }

    /** @return os veículos cadastrados. */
    public List<Veiculo> listarVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    /** @return os usuários cadastrados. */
    public List<Usuario> listarUsuarios() {
        return Collections.unmodifiableList(usuarios);
    }

    private Veiculo buscarVeiculoPorCodigo(String codigo) {
        for (Veiculo v : veiculos) {
            if (v.getCodigo().equals(codigo)) {
                return v;
            }
        }
        return null;
    }

    private Usuario buscarUsuarioPorEmail(String email) {
        for (Usuario u : usuarios) {
            if(u.getEmail().equals(email)) {
                return u;
            }
        }
        return null;
    }

    /** Registra uma recarga na carteira do usuário. */
    public void registrarRecarga(String email, LocalDate data, LocalTime hora, double valor) {
        buscarUsuario(email).getCarteiraCreditos().adicionarRecarga(new Recarga(data, hora, valor));
    }

    /** Libera o veículo para o usuário, se as regras de início de viagem permitirem. */
    public void iniciarViagem(String email, String codigoVeiculo, String nomeEstacao, LocalDate data, LocalTime hora) {
      buscarUsuario(email).iniciarViagem(buscarVeiculo(codigoVeiculo), buscarEstacao(nomeEstacao), data, hora);
    }

    /** @return a viagem encerrada, com duração e valor calculados. */
    public Viagem encerrarViagem(String email, String nomeEstacaoDestino, LocalDate data, LocalTime hora) {
        return buscarUsuario(email).encerrarViagem(buscarEstacao(nomeEstacaoDestino), data, hora);
    }

    // ================= Manutenção e bateria =================

    /** Envia o veículo para manutenção. */
    public void enviarParaManutencao(String codigo) {
        buscarVeiculo(codigo).enviarParaManutencao();
    }

    /** Devolve o veículo da manutenção para a operação. */
    public void devolverManutencao(String codigo) {
        buscarVeiculo(codigo).devolverManutencao();
    }

    /** Recarrega a bateria do veículo. Só vale para elétricos que não estão em uso. */
    public void recarregarBateria(String codigo) {
        buscarVeiculo(codigo).recarregarBateria();
    }

    // ================= Veículos disponíveis =================

    /** @return os veículos disponíveis na estação informada. */
    public List<Veiculo> consultarVeiculosDisponiveis(String nomeEstacao) {
        return buscarEstacao(nomeEstacao).listarVeiculosDisponiveis();
    }

    // ================= Extrato =================

    /** @return o extrato do usuário em ordem cronológica. */
    public List<LancamentoExtrato> gerarExtrato(String email) {
        return buscarUsuario(email).gerarExtrato();
    }

    // ================= Faturamento =================

    /** @return quantidade e valor das viagens encerradas no período, por tipo de veículo. */
    public Faturamento consultarFaturamento(LocalDate inicio, LocalDate fim) {
        Faturamento faturamento = new Faturamento(inicio, fim);

        for (Usuario u : usuarios) {
            for (Viagem v : u.getViagensConcluidas()) {
                LocalDate dataFim = v.getDataFim();
                if (!dataFim.isBefore(inicio) && !dataFim.isAfter(fim)) {
                    faturamento.registrarViagem(v);
                }
            }
        }

        return faturamento;
    }
}