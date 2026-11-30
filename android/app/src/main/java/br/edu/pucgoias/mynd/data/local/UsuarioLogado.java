package br.edu.pucgoias.mynd.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

import br.edu.pucgoias.mynd.data.remoto.dto.TokenResponse;

/**
 * Guarda no celular quem está logado: token JWT, validade, perfil e nome.
 * Usa SharedPreferences (privado do app; outros apps não conseguem ler).
 */
public class UsuarioLogado {

    private static final String ARQUIVO = "usuario_logado";
    private static final String CHAVE_TOKEN = "token";
    private static final String CHAVE_EXPIRA_EM = "expira_em";
    private static final String CHAVE_PERFIL = "perfil";
    private static final String CHAVE_NOME = "nome";

    private final Context context;
    private final SharedPreferences preferencias;

    public UsuarioLogado(Context context) {
        // getApplicationContext evita prender uma Activity na memória.
        this.context = context.getApplicationContext();
        this.preferencias = this.context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    /** Chamado depois de um login ou cadastro que deu certo. */
    public void salvar(TokenResponse resposta) {
        preferencias.edit()
                .putString(CHAVE_TOKEN, resposta.token)
                .putString(CHAVE_EXPIRA_EM, resposta.expiraEm)
                .putString(CHAVE_PERFIL, resposta.usuario.perfil)
                .putString(CHAVE_NOME, resposta.usuario.nome)
                .apply();
    }

    /** Há token e ele ainda não venceu? */
    public boolean estaLogado() {
        String token = getToken();
        String expiraEm = preferencias.getString(CHAVE_EXPIRA_EM, null);
        if (token == null || expiraEm == null) {
            return false;
        }
        try {
            return OffsetDateTime.parse(expiraEm).isAfter(OffsetDateTime.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public String getToken() {
        return preferencias.getString(CHAVE_TOKEN, null);
    }

    /** PACIENTE ou PSICOLOGA. */
    public String getPerfil() {
        return preferencias.getString(CHAVE_PERFIL, null);
    }

    public String getNome() {
        return preferencias.getString(CHAVE_NOME, null);
    }

    /** Logout ou 401: esquece o login e apaga a cópia local das sessões (US17). */
    public void sair() {
        preferencias.edit().clear().apply();
        BancoLocal.apagarDadosDoUsuario(context);
    }
}