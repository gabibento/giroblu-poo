package model;

import java.io.Serializable;

import model.exceptions.GiroBluException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Estação com um número fixo de vagas. Veículos parados ou em manutenção ocupam vaga. */
public class Estacao implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private int capacidade;
    private List<Veiculo> veiculos;

    public Estacao(String nome, int capacidade) {

        if (nome == null || nome.trim().isEmpty()) {
            throw new GiroBluException("Nome da estação obrigatório");
        }

        if (capacidade <= 0) {
            throw new GiroBluException("Capacidade da estação deve ser maior que zero vagas");
        }
        this.nome = nome;
        this.capacidade = capacidade;
        this.veiculos = new ArrayList<>();
    }

    /** Estaciona o veículo. Lança GiroBluException se não houver vaga. */
    protected void adicionarVeiculo(Veiculo veiculo) {

        if (veiculos.size() >= capacidade) {
            throw new GiroBluException("Estação sem vagas disponíveis");
        }

        if (veiculos.contains(veiculo)) {
            throw new IllegalStateException("Veículo já está nesta estação");
        }

        veiculos.add(veiculo);
        veiculo.setEstacao(this);
    }

    /** Tira o veículo da estação quando ele sai para uma viagem. */
    protected void removerVeiculo(Veiculo veiculo) {

        if (!veiculos.contains(veiculo)){
            throw new IllegalStateException("Veículo não encontrado nesta estação");
        }

        veiculos.remove(veiculo);
        veiculo.setEstacao(null);
    }

    public int getVagasDisponiveis() {
        return capacidade - veiculos.size();
    }

    /** @return os veículos com status DISPONIVEL, mesmo os elétricos com pouca bateria. */
    public List<Veiculo> listarVeiculosDisponiveis() {
        List<Veiculo> disponiveis = new ArrayList<>();

        for (Veiculo veiculo : veiculos) {
            if (veiculo.getStatus() == StatusVeiculo.DISPONIVEL) {
                disponiveis.add(veiculo);
            }
        }

        return disponiveis;
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }


}