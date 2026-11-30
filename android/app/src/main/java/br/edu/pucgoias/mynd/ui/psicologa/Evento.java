package br.edu.pucgoias.mynd.ui.psicologa;

/**
 * Mensagem que deve aparecer uma vez só (ex.: "Faixa salva").
 * Sem isso, ao girar a tela o LiveData entregaria a mesma mensagem de novo.
 */
public final class Evento<T> {

    private final T conteudo;
    private boolean tratado;

    public Evento(T conteudo) {
        this.conteudo = conteudo;
    }

    /** Devolve o conteúdo na primeira chamada e null nas seguintes. */
    public T pegarSeNaoTratado() {
        if (tratado) {
            return null;
        }
        tratado = true;
        return conteudo;
    }
}
