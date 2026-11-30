package br.edu.pucgoias.mynd.data.repositorio;

import android.content.Context;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.ClienteApi;
import br.edu.pucgoias.mynd.data.remoto.MyndApi;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.domain.Sessao;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Camada de dados das telas do paciente (mesmo padrão do PsicologaRepository).
 * As telas pedem os dados aqui e não sabem que existe Retrofit.
 * É aqui que o cache local (Room) vai entrar para o modo offline.
 */
public class PacienteRepository {

    private final MyndApi api;
    private final Context context;

    public PacienteRepository(Context context) {
        this.context = context.getApplicationContext();
        this.api = ClienteApi.get(this.context);
    }

    // ===== Sessões =====

    /** Todas as sessões do paciente, já convertidas para o objeto das telas. */
    public void listarSessoes(Retorno<List<Sessao>> retorno) {
        api.listarSessoes().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<SessaoResponse>> call,
                                   @NonNull Response<List<SessaoResponse>> resposta) {
                if (!resposta.isSuccessful() || resposta.body() == null) {
                    retorno.erro(mensagemDoErro(resposta));
                    return;
                }
                List<Sessao> sessoes = new ArrayList<>();
                for (SessaoResponse item : resposta.body()) {
                    sessoes.add(item.paraDominio());
                }
                retorno.sucesso(sessoes);
            }

            @Override
            public void onFailure(@NonNull Call<List<SessaoResponse>> call, @NonNull Throwable erro) {
                retorno.erro(context.getString(R.string.erro_sem_conexao));
            }
        });
    }

    // ===== Erros =====

    /** Traduz o erro da API (contrato 1.6) numa mensagem pronta para a tela. */
    private String mensagemDoErro(Response<?> resposta) {
        ErroResposta erro = ClienteApi.lerErro(resposta);
        if (erro == null || erro.mensagem == null) {
            return context.getString(R.string.erro_inesperado);
        }
        return erro.mensagem;
    }
}