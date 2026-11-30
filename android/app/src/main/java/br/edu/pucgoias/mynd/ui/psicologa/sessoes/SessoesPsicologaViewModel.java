package br.edu.pucgoias.mynd.ui.psicologa.sessoes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.repositorio.PsicologaRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.ui.psicologa.Estado;
import br.edu.pucgoias.mynd.ui.psicologa.Evento;

/** Aba Sessões da psicóloga: lista com filtro por status e marcação de REALIZADA ou FALTA. */
public class SessoesPsicologaViewModel extends AndroidViewModel {

    private final PsicologaRepository repositorio;
    private final MutableLiveData<Estado<List<ItemSessao>>> sessoes = new MutableLiveData<>();
    private final MutableLiveData<Evento<String>> mensagem = new MutableLiveData<>();

    /** null = todas. */
    private StatusSessao statusFiltro = StatusSessao.AGENDADA;

    public SessoesPsicologaViewModel(@NonNull Application application) {
        super(application);
        repositorio = new PsicologaRepository(application);
        carregar();
    }

    public LiveData<Estado<List<ItemSessao>>> getSessoes() {
        return sessoes;
    }

    public LiveData<Evento<String>> getMensagem() {
        return mensagem;
    }

    public void filtrar(StatusSessao status) {
        statusFiltro = status;
        carregar();
    }

    public void carregar() {
        sessoes.setValue(Estado.carregando());
        // Agendadas: da mais antiga para a mais nova (as que já começaram e faltam marcar vêm primeiro).
        String ordem = statusFiltro == StatusSessao.AGENDADA ? "asc" : "desc";
        String status = statusFiltro == null ? null : statusFiltro.name();
        repositorio.listarSessoes(status, null, null, ordem, null, new Retorno<List<SessaoResponse>>() {
            @Override
            public void sucesso(List<SessaoResponse> dados) {
                List<ItemSessao> itens = new ArrayList<>();
                for (SessaoResponse s : dados) {
                    itens.add(new ItemSessao(s, null));
                }
                sessoes.setValue(Estado.sucesso(itens));
            }

            @Override
            public void erro(String texto) {
                sessoes.setValue(Estado.erro(texto));
            }
        });
    }

    public void marcar(long sessaoId, StatusSessao status) {
        repositorio.marcarStatus(sessaoId, status, new Retorno<SessaoResponse>() {
            @Override
            public void sucesso(SessaoResponse dados) {
                mensagem.setValue(new Evento<>(getApplication().getString(
                        StatusSessao.REALIZADA.equals(status) ? R.string.psi_marcada_realizada
                                : R.string.psi_marcada_falta)));
                carregar();
            }

            @Override
            public void erro(String texto) {
                mensagem.setValue(new Evento<>(texto));
            }
        });
    }
}
