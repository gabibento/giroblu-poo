package model;

/** Situação do veículo. Só um veículo DISPONIVEL pode ser liberado para viagem. */
public enum StatusVeiculo {
    DISPONIVEL, EM_USO, EM_MANUTENCAO;
}
