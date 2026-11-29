package br.edu.pucgoias.mynd.api.dto;

import java.time.OffsetDateTime;

/** Resposta do cadastro e do login: token JWT, validade e usuário. */
public record TokenResponse(String token, OffsetDateTime expiraEm, UsuarioResumo usuario) {
}
