package br.edu.pucgoias.mynd.ui.psicologa;

/**
 * Estado de uma tela que carrega dados da API: carregando, com dados ou com erro.
 * O ViewModel publica um Estado e o Fragment só desenha o que recebe (R10).
 */
public final class Estado<T> {

    public enum Tipo { CARREGANDO, SUCESSO, ERRO }

    public final Tipo tipo;
    public final T dados;
    public final String mensagem;

    private Estado(Tipo tipo, T dados, String mensagem) {
        this.tipo = tipo;
        this.dados = dados;
        this.mensagem = mensagem;
    }

    public static <T> Estado<T> carregando() {
        return new Estado<>(Tipo.CARREGANDO, null, null);
    }

    public static <T> Estado<T> sucesso(T dados) {
        return new Estado<>(Tipo.SUCESSO, dados, null);
    }

    public static <T> Estado<T> erro(String mensagem) {
        return new Estado<>(Tipo.ERRO, null, mensagem);
    }
}
