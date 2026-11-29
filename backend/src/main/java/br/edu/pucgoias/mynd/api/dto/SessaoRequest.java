package br.edu.pucgoias.mynd.api.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;

/** Corpo do POST /sessoes (contrato 3.12). */
public record SessaoRequest(

        @NotNull(message = "Informe a psicóloga.")
        Long psicologaId,

        @NotNull(message = "Informe a data e hora de início.")
        OffsetDateTime inicio) {
}
