package br.edu.pucgoias.mynd.data.remoto.dto;

/** Resposta do POST /auth/login e do POST /auth/cadastro (contrato 3.2 e 3.3). */
public class TokenResponse {

    /** JWT que vai no cabeçalho "Authorization: Bearer <token>" das próximas chamadas. */
    public String token;
    /** Data e hora em que o token deixa de valer (24 h depois do login). */
    public String expiraEm;
    public UsuarioResumo usuario;
}