package model.exceptions;

/** Exceção para regras de negócio violadas. A tela mostra a mensagem ao usuário. */
public class GiroBluException extends RuntimeException {

    public GiroBluException(String mensagem) {
        super(mensagem);
    }
}
