package br.edu.pucgoias.mynd.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do POST /sessoes/{id}/evolucao e do PUT /evolucoes/{id} (contrato 3.22). */
public record EvolucaoRequest(

        @NotBlank(message = "Escreva o texto da evolução.")
        @Size(min = 10, max = 5000, message = "O texto deve ter de 10 a 5000 caracteres.")
        String texto,

        /** Opcional: se não vier, a evolução não é compartilhada com o paciente. */
        Boolean compartilhada) {

    public boolean compartilhadaOuFalse() {
        return Boolean.TRUE.equals(compartilhada);
    }
}
