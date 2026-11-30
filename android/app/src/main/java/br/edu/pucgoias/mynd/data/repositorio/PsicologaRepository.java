package br.edu.pucgoias.mynd.data.repositorio;

import android.content.Context;

import androidx.annotation.NonNull;

import java.util.List;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.data.remoto.ClienteApi;
import br.edu.pucgoias.mynd.data.remoto.MyndApiPsicologa;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.DisponibilidadeDto;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.PacienteResumoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.StatusRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Camada de dados da área da psicóloga (MVVM + Repository).
 * Os ViewModels chamam estes métodos e não sabem que existe Retrofit.
 * Aqui também se traduz o erro da API (contrato 1.6) em uma mensagem para a tela.
 */
public class PsicologaRepository {

    private static final int HTTP_NAO_AUTENTICADO = 401;

    private final MyndApiPsicologa api;
    private final Context context;

    public PsicologaRepository(Context context) {
        this.context = context.getApplicationContext();
        this.api = ClienteApi.psicologa(this.context);
    }

    // ===== Disponibilidade =====

    public void listarDisponibilidades(Retorno<List<DisponibilidadeDto>> retorno) {
        executar(api.listarDisponibilidades(), retorno);
    }

    /** id == 0 cria; id > 0 altera. */
    public void salvarDisponibilidade(long id, DisponibilidadeDto faixa, Retorno<DisponibilidadeDto> retorno) {
        executar(id == 0 ? api.criarDisponibilidade(faixa) : api.alterarDisponibilidade(id, faixa), retorno);
    }

    public void excluirDisponibilidade(long id, Retorno<Void> retorno) {
        executar(api.excluirDisponibilidade(id), retorno);
    }

    // ===== Sessões =====

    public void listarSessoes(String status, String de, String ate, String ordem, Long pacienteId,
                              Retorno<List<SessaoResponse>> retorno) {
        executar(api.listarSessoes(status, de, ate, ordem, pacienteId), retorno);
    }

    /** Devolve null quando a API responde 204 (não há próxima sessão). */
    public void proximaSessao(Retorno<SessaoResponse> retorno) {
        executar(api.proximaSessao(), retorno);
    }

    /** status = REALIZADA ou FALTA. */
    public void marcarStatus(long sessaoId, StatusSessao status, Retorno<SessaoResponse> retorno) {
        executar(api.alterarStatus(sessaoId, new StatusRequest(status.name())), retorno);
    }

    // ===== Pacientes e prontuário =====

    public void listarPacientes(String busca, Retorno<List<PacienteResumoDto>> retorno) {
        executar(api.listarPacientes(busca), retorno);
    }

    public void listarEvolucoes(long pacienteId, Retorno<List<EvolucaoDto>> retorno) {
        executar(api.listarEvolucoes(pacienteId), retorno);
    }

    public void registrarEvolucao(long sessaoId, EvolucaoRequest corpo, Retorno<EvolucaoDto> retorno) {
        executar(api.registrarEvolucao(sessaoId, corpo), retorno);
    }

    public void alterarEvolucao(long id, EvolucaoRequest corpo, Retorno<EvolucaoDto> retorno) {
        executar(api.alterarEvolucao(id, corpo), retorno);
    }

    public void excluirEvolucao(long id, Retorno<Void> retorno) {
        executar(api.excluirEvolucao(id), retorno);
    }

    // ===== Chamada genérica =====

    /** O Retrofit faz a chamada em segundo plano e devolve o resultado na thread principal. */
    private <T> void executar(Call<T> chamada, Retorno<T> retorno) {
        chamada.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> resposta) {
                if (resposta.isSuccessful()) {
                    retorno.sucesso(resposta.body()); // 204 chega aqui com body null
                } else {
                    retorno.erro(mensagemDoErro(resposta));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable erro) {
                retorno.erro(context.getString(R.string.erro_sem_conexao));
            }
        });
    }

    private String mensagemDoErro(Response<?> resposta) {
        if (resposta.code() == HTTP_NAO_AUTENTICADO) {
            return context.getString(R.string.psi_erro_sessao_expirada);
        }
        ErroResposta erro = ClienteApi.lerErro(resposta);
        if (erro == null || erro.mensagem == null) {
            return context.getString(R.string.erro_inesperado);
        }
        // Erro de validação: a mensagem do campo é mais útil que "Verifique os campos informados."
        if (erro.campos != null && !erro.campos.isEmpty()) {
            return erro.campos.values().iterator().next();
        }
        return erro.mensagem;
    }
}
