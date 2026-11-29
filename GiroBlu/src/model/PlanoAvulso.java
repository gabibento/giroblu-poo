package model;

/** Plano Avulso: paga o desbloqueio e todos os minutos, pelo preço cheio. */
public class PlanoAvulso implements Plano {

    private static final long serialVersionUID = 1L;

    @Override
    public double calcularValorViagem(Veiculo veiculo, int duracaoMinutos) {
        return veiculo.getTaxaDesbloqueio() + veiculo.getTaxaMinuto() * duracaoMinutos;
    }

    @Override
    public String getNome() {
        return "Avulso";
    }

    @Override
    public String toString() {
        return getNome();
    }
}
