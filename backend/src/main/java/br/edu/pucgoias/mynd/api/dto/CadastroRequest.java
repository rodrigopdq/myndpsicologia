package br.edu.pucgoias.mynd.api.dto;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Corpo do POST /auth/cadastro (contrato 3.2), com as validações do contrato. */
public record CadastroRequest(

        @NotBlank(message = "Informe o nome.")
        @Size(min = 3, max = 100, message = "O nome deve ter de 3 a 100 caracteres.")
        String nome,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        String email,

        @NotBlank(message = "Informe o CPF.")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos, só números.")
        @CPF(message = "CPF inválido.") // confere os dígitos verificadores
        String cpf,

        @NotBlank(message = "Informe o telefone.")
        @Pattern(regexp = "\\d{10,11}", message = "O telefone deve ter 10 ou 11 dígitos, só números.")
        String telefone,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, message = "Mínimo de 8 caracteres.")
        String senha) {
}
