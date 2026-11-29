package model.exceptions;

/** Lançada quando o veículo está em uso, em manutenção ou sem bateria suficiente. */
public class VeiculoIndisponivelException extends GiroBluException {
    public VeiculoIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public VeiculoIndisponivelException() {
        super("Veículo indisponível no momento");
    }
}
