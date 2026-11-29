package model;

import java.io.Serializable;

/** Regra de cobrança de um plano. */
public interface Plano extends Serializable {

    /** @return o valor da viagem para esse veículo e a duração. */
    double calcularValorViagem(Veiculo veiculo, int duracaoMinutos);

    String getNome();

}
