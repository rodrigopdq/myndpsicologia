package br.edu.pucgoias.mynd.data.remoto.dto;

/** Objeto "Usuario (resumo)" que vem dentro do token (contrato 2.1). */
public class UsuarioResumo {

    public static final String PACIENTE = "PACIENTE";
    public static final String PSICOLOGA = "PSICOLOGA";

    public long id;
    public String nome;
    public String email;
    /** PACIENTE ou PSICOLOGA: decide qual menu o app mostra. */
    public String perfil;
}