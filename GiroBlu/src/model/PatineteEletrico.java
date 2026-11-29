package model;

/**
 * Patinete elétrico: desbloqueio de R$ 3,00, R$ 0,40 por minuto e 2% de bateria por minuto.
 * É cobrado pelo preço cheio no plano Universitário.
 */
public class PatineteEletrico extends VeiculoEletrico {

    private static final long serialVersionUID = 1L;

    private final static double TAXA_DESBLOQUEIO = 3.0;
    private final static double TAXA_MINUTO = 0.40;

    public PatineteEletrico(String codigo, String modelo, Estacao estacao, StatusVeiculo status) {
        super(codigo, modelo, estacao, status);
    }

    @Override
    public String getTipo() {
        return "Patinete Elétrico";
    }

    @Override
    public double getTaxaDesbloqueio() {
        return TAXA_DESBLOQUEIO;
    }

    @Override
    public double getTaxaMinuto() {
        return TAXA_MINUTO;
    }

    @Override
    public double getDescontoUniversitario() {
        return 0;
    }

    @Override
    protected int getConsumoPorMinuto() {
        return 2;
    }
}
