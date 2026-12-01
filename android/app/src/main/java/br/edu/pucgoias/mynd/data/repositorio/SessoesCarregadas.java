package br.edu.pucgoias.mynd.data.repositorio;

import java.util.List;

import br.edu.pucgoias.mynd.domain.Sessao;

/** Lista de sessões e de onde ela veio: da API ou da cópia do aparelho (sem conexão, R5). */
public class SessoesCarregadas {

    public final List<Sessao> sessoes;
    /** true quando a API não respondeu e a lista é a última cópia salva. */
    public final boolean doAparelho;

    public SessoesCarregadas(List<Sessao> sessoes, boolean doAparelho) {
        this.sessoes = sessoes;
        this.doAparelho = doAparelho;
    }
}