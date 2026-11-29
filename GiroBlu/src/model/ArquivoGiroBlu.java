package model;

import java.io.*;

/**
 * CAMADA DE NEGÓCIO (persistência)
 *
 * Grava e lê o sistema inteiro num arquivo binário (serialização).
 * Os erros são lançados para a tela tratar.
 */
public class ArquivoGiroBlu {

    public static final String CAMINHO_PADRAO = "dados/giroblu.dat";

    private final File arquivo;

    public ArquivoGiroBlu() {
        this(CAMINHO_PADRAO);
    }

    public ArquivoGiroBlu(String caminho) {
        this.arquivo = new File(caminho);
    }

    /** Grava o sistema no arquivo, criando a pasta se ela não existir. */
    public void gravar(SistemaGiroBlu giroBlu) throws IOException {

        File pasta = arquivo.getParentFile();
        if (pasta != null) {
            pasta.mkdirs();
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(
                        new FileOutputStream(arquivo)))) {
            oos.writeObject(giroBlu);
        }
    }

    /** @return o sistema gravado, ou um sistema vazio se o arquivo ainda não existir. */
    public SistemaGiroBlu ler() throws IOException, ClassNotFoundException {
        if (!arquivo.exists()) {
            return new SistemaGiroBlu();
        }


        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(
                        new FileInputStream(arquivo)))) {
            return (SistemaGiroBlu) ois.readObject();
        }
    }

}
