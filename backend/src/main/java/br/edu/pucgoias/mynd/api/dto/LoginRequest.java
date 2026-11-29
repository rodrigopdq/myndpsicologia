package br.edu.pucgoias.mynd.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Corpo do POST /auth/login (contrato 3.3). */
public record LoginRequest(

        @NotBlank(message = "Informe o e-mail.")
        String email,

        @NotBlank(message = "Informe a senha.")
        String senha) {
}
