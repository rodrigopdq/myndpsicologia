package br.edu.pucgoias.mynd.data.repositorio;

/** Resposta assíncrona do repositório: chega na thread principal, pronta para a tela. */
public interface Retorno<T> {

    void sucesso(T dados);

    /** mensagem já está em português e pode ir direto para a tela. */
    void erro(String mensagem);
}
