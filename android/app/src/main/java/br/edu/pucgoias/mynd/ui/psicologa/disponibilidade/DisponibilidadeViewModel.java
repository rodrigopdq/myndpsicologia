package br.edu.pucgoias.mynd.ui.psicologa.disponibilidade;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.time.LocalTime;
import java.util.List;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.DisponibilidadeDto;
import br.edu.pucgoias.mynd.data.repositorio.PsicologaRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.ui.psicologa.Estado;
import br.edu.pucgoias.mynd.ui.psicologa.Evento;

/**
 * US05: a psicóloga lista, cria, edita e exclui as faixas de atendimento.
 * A regra de sobreposição é validada na API (409 DISPONIBILIDADE_SOBREPOSTA);
 * o app só mostra a mensagem que vier.
 */
public class DisponibilidadeViewModel extends AndroidViewModel {

    private final PsicologaRepository repositorio;
    private final MutableLiveData<Estado<List<DisponibilidadeDto>>> faixas = new MutableLiveData<>();
    private final MutableLiveData<Evento<String>> mensagem = new MutableLiveData<>();

    public DisponibilidadeViewModel(@NonNull Application application) {
        super(application);
        repositorio = new PsicologaRepository(application);
        carregar();
    }

    public LiveData<Estado<List<DisponibilidadeDto>>> getFaixas() {
        return faixas;
    }

    public LiveData<Evento<String>> getMensagem() {
        return mensagem;
    }

    public void carregar() {
        faixas.setValue(Estado.carregando());
        repositorio.listarDisponibilidades(new Retorno<List<DisponibilidadeDto>>() {
            @Override
            public void sucesso(List<DisponibilidadeDto> dados) {
                faixas.setValue(Estado.sucesso(dados));
            }

            @Override
            public void erro(String texto) {
                faixas.setValue(Estado.erro(texto));
            }
        });
    }

    /** id == 0 cria uma faixa nova. */
    public void salvar(long id, String diaSemana, LocalTime horaInicio, LocalTime horaFim) {
        DisponibilidadeDto faixa = new DisponibilidadeDto(diaSemana, horaInicio, horaFim);
        repositorio.salvarDisponibilidade(id, faixa, new Retorno<DisponibilidadeDto>() {
            @Override
            public void sucesso(DisponibilidadeDto dados) {
                avisar(getApplication().getString(R.string.psi_disp_salva));
                carregar();
            }

            @Override
            public void erro(String texto) {
                avisar(texto);
            }
        });
    }

    public void excluir(long id) {
        repositorio.excluirDisponibilidade(id, new Retorno<Void>() {
            @Override
            public void sucesso(Void dados) {
                avisar(getApplication().getString(R.string.psi_disp_excluida));
                carregar();
            }

            @Override
            public void erro(String texto) {
                avisar(texto);
            }
        });
    }

    private void avisar(String texto) {
        mensagem.setValue(new Evento<>(texto));
    }
}
