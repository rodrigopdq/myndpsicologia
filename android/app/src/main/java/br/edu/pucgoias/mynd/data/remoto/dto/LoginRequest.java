package br.edu.pucgoias.mynd.data.remoto.dto;

/** Corpo do POST /auth/login (contrato 3.3). */
public class LoginRequest {

    public final String email;
    public final String senha;

    public LoginRequest(String email, String senha) {
        this.email = email;
        this.senha = senha;
    }
}