package br.edu.pucgoias.mynd.api.dto;

/** Resposta do POST /sessoes/{id}/cancelar (contrato 3.17). */
public record CancelamentoResponse(SessaoResponse sessao, boolean tardio) {
}
