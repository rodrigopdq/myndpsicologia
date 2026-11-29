package br.edu.pucgoias.mynd.api.dto;

import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import jakarta.validation.constraints.NotNull;

/** Corpo do PATCH /sessoes/{id}/status (contrato 3.19). Aceita REALIZADA ou FALTA. */
public record StatusSessaoRequest(
        @NotNull(message = "Informe REALIZADA ou FALTA.")
        StatusSessao status) {
}
