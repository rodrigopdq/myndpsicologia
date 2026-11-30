package br.edu.pucgoias.mynd.data.repositorio;

import android.content.Context;

import androidx.annotation.NonNull;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.ClienteApi;
import br.edu.pucgoias.mynd.data.remoto.MyndApi;
import br.edu.pucgoias.mynd.data.remoto.dto.DiaHorariosResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import br.edu.pucgoias.mynd.data.remoto.dto.JornadaResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.PsicologaResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoRequest;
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
        executar(api.listarSessoes(), PacienteRepository::paraDominio, retorno);
    }

    /** Devolve null quando a API responde 204 (não há próxima sessão). */
    public void proximaSessao(Retorno<Sessao> retorno) {
        executar(api.proximaSessao(), SessaoResponse::paraDominio, retorno);
    }

    /** RN01 é conferida de novo pela API; se o horário acabou de ser ocupado, vem a mensagem dela. */
    public void agendar(long psicologaId, OffsetDateTime inicio, Retorno<Sessao> retorno) {
        executar(api.agendar(new SessaoRequest(psicologaId, inicio)), SessaoResponse::paraDominio, retorno);
    }

    /** RN02: devolve true quando a API registrou como cancelamento tardio. */
    public void cancelar(long sessaoId, Retorno<Boolean> retorno) {
        executar(api.cancelar(sessaoId), resposta -> resposta.tardio, retorno);
    }

    // ===== Psicólogas e horários =====

    public void listarPsicologas(Retorno<List<PsicologaResponse>> retorno) {
        executar(api.listarPsicologas(), lista -> lista, retorno);
    }

    public void horariosLivres(long psicologaId, LocalDate inicio, LocalDate fim,
                               Retorno<List<DiaHorariosResponse>> retorno) {
        executar(api.horariosLivres(psicologaId, inicio, fim), lista -> lista, retorno);
    }

    // ===== Jornada =====

    public void jornada(Retorno<JornadaResponse> retorno) {
        executar(api.jornada(), resposta -> resposta, retorno);
    }

    // ===== Chamada genérica =====

    /**
     * Faz a chamada em segundo plano e devolve o resultado na thread principal.
     * Resposta de sucesso sem corpo (204) chega como null.
     * @param converter transforma o que a API devolve no que a tela usa
     */
    private <A, T> void executar(Call<A> chamada, Function<A, T> converter, Retorno<T> retorno) {
        chamada.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<A> call, @NonNull Response<A> resposta) {
                if (!resposta.isSuccessful()) {
                    retorno.erro(mensagemDoErro(resposta));
                    return;
                }
                A corpo = resposta.body();
                retorno.sucesso(corpo == null ? null : converter.apply(corpo));
            }

            @Override
            public void onFailure(@NonNull Call<A> call, @NonNull Throwable erro) {
                retorno.erro(context.getString(R.string.erro_sem_conexao));
            }
        });
    }

    private static List<Sessao> paraDominio(List<SessaoResponse> lista) {
        List<Sessao> sessoes = new ArrayList<>();
        for (SessaoResponse item : lista) {
            sessoes.add(item.paraDominio());
        }
        return sessoes;
    }

    /** Traduz o erro da API (contrato 1.6) numa mensagem pronta para a tela. */
    private String mensagemDoErro(Response<?> resposta) {
        ErroResposta erro = ClienteApi.lerErro(resposta);
        if (erro == null || erro.mensagem == null) {
            return context.getString(R.string.erro_inesperado);
        }
        return erro.mensagem;
    }
}