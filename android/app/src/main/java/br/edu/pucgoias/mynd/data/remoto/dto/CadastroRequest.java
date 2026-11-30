package br.edu.pucgoias.mynd.data.remoto.dto;

/** Corpo do POST /auth/cadastro (contrato 3.2). CPF e telefone vão só com números. */
public class CadastroRequest {

    public final String nome;
    public final String email;
    public final String cpf;
    public final String telefone;
    public final String senha;

    public CadastroRequest(String nome, String email, String cpf, String telefone, String senha) {
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.telefone = telefone;
        this.senha = senha;
    }
}