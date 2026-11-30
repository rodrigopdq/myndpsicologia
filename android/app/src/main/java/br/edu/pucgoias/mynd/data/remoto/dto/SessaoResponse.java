package br.edu.pucgoias.mynd.data.remoto.dto;

import java.time.OffsetDateTime;

import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.domain.StatusSessao;

/**
 * Objeto "Sessao" da API (contrato 2.3). Usado em GET /sessoes, /sessoes/proxima, /sessoes/{id}
 * e nas respostas de agendar, cancelar e mudar status.
 */
public class SessaoResponse {

    public long id;
    /** Com fuso, ex.: 2026-12-04T15:30:00-03:00. Lido pelo AdaptadorDeTexto. */
    public OffsetDateTime inicio;
    public OffsetDateTime fim;
    /** O Gson converte o texto "AGENDADA" etc. direto para o enum, pelos nomes iguais. */
    public StatusSessao status;
    public Pessoa paciente;
    public Psicologa psicologa;
    /** RN03: true de 10 min antes do início até o fim. Calculado pela API. */
    public boolean salaAberta;

    /** Resumo do paciente dentro da sessão. */
    public static class Pessoa {
        public long id;
        public String nome;
    }

    /** Resumo da psicóloga dentro da sessão. */
    public static class Psicologa {
        public long id;
        public String nome;
        public String crp;
    }

    /**
     * Converte para o objeto que as telas usam.
     * A API já manda o horário de Brasília (-03:00), então basta tirar o fuso.
     */
    public Sessao paraDominio() {
        return new Sessao(id, inicio.toLocalDateTime(), fim.toLocalDateTime(),
                psicologa.nome, psicologa.crp, status);
    }
}