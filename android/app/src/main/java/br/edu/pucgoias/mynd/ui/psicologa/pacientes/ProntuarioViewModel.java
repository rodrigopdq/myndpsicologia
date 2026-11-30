package br.edu.pucgoias.mynd.ui.psicologa.pacientes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.repositorio.PsicologaRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.ui.psicologa.Estado;
import br.edu.pucgoias.mynd.ui.psicologa.Evento;
import br.edu.pucgoias.mynd.ui.psicologa.sessoes.ItemSessao;

/**
 * Prontuário de um paciente (US14, RN04).
 * Junta duas chamadas: as sessões do paciente e as evoluções, e liga cada evolução à sua sessão.
 * As regras (só REALIZADA, uma por sessão, excluir só em 24 h) são da API; o app só reflete.
 */
public class ProntuarioViewModel extends AndroidViewModel {

    private final PsicologaRepository repositorio;
    private final MutableLiveData<Estado<List<ItemSessao>>> itens = new MutableLiveData<>();
    private final MutableLiveData<Evento<String>> mensagem = new MutableLiveData<>();
    private long pacienteId;

    public ProntuarioViewModel(@NonNull Application application) {
        super(application);
        repositorio = new PsicologaRepository(application);
    }

    public LiveData<Estado<List<ItemSessao>>> getItens() {
        return itens;
    }

    public LiveData<Evento<String>> getMensagem() {
        return mensagem;
    }

    /** Chamado pelo Fragment. Só carrega na primeira vez (ao girar a tela, reaproveita). */
    public void iniciar(long pacienteId) {
        if (this.pacienteId == pacienteId && itens.getValue() != null) {
            return;
        }
        this.pacienteId = pacienteId;
        carregar();
    }

    public void carregar() {
        itens.setValue(Estado.carregando());
        repositorio.listarSessoes(null, null, null, "desc", pacienteId, new Retorno<List<SessaoResponse>>() {
            @Override
            public void sucesso(List<SessaoResponse> sessoes) {
                carregarEvolucoes(sessoes);
            }

            @Override
            public void erro(String texto) {
                itens.setValue(Estado.erro(texto));
            }
        });
    }

    private void carregarEvolucoes(List<SessaoResponse> sessoes) {
        repositorio.listarEvolucoes(pacienteId, new Retorno<List<EvolucaoDto>>() {
            @Override
            public void sucesso(List<EvolucaoDto> evolucoes) {
                Map<Long, EvolucaoDto> porSessao = new HashMap<>();
                for (EvolucaoDto e : evolucoes) {
                    porSessao.put(e.sessaoId, e);
                }
                List<ItemSessao> lista = new ArrayList<>();
                for (SessaoResponse s : sessoes) {
                    lista.add(new ItemSessao(s, porSessao.get(s.id)));
                }
                itens.setValue(Estado.sucesso(lista));
            }

            @Override
            public void erro(String texto) {
                itens.setValue(Estado.erro(texto));
            }
        });
    }

    public void marcar(long sessaoId, StatusSessao status) {
        repositorio.marcarStatus(sessaoId, status, recarregarAvisando(
                StatusSessao.REALIZADA.equals(status) ? R.string.psi_marcada_realizada : R.string.psi_marcada_falta));
    }

    /** evolucaoId == 0: registra nova evolução na sessão; senão, altera a existente. */
    public void salvarEvolucao(long sessaoId, long evolucaoId, String texto, boolean compartilhada) {
        EvolucaoRequest corpo = new EvolucaoRequest(texto, compartilhada);
        if (evolucaoId == 0) {
            repositorio.registrarEvolucao(sessaoId, corpo, recarregarAvisando(R.string.psi_evolucao_salva));
        } else {
            repositorio.alterarEvolucao(evolucaoId, corpo, recarregarAvisando(R.string.psi_evolucao_salva));
        }
    }

    public void excluirEvolucao(long evolucaoId) {
        repositorio.excluirEvolucao(evolucaoId, recarregarAvisando(R.string.psi_evolucao_excluida));
    }

    /** Depois de uma alteração: mostra a mensagem e recarrega a lista; em erro, mostra o motivo da API. */
    private <T> Retorno<T> recarregarAvisando(int mensagemSucesso) {
        return new Retorno<T>() {
            @Override
            public void sucesso(T dados) {
                mensagem.setValue(new Evento<>(getApplication().getString(mensagemSucesso)));
                carregar();
            }

            @Override
            public void erro(String texto) {
                mensagem.setValue(new Evento<>(texto));
            }
        };
    }
}
