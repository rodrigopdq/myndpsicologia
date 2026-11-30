package br.edu.pucgoias.mynd.data.remoto.dto;

/** Resposta do POST /sessoes/{id}/cancelar (contrato 3.17). */
public class CancelamentoResponse {

    /** A sessão já com o status novo: CANCELADA ou CANCELAMENTO_TARDIO. */
    public SessaoResponse sessao;
    /** true quando faltavam menos de 24 h (RN02). Quem decide é a API. */
    public boolean tardio;
}