package br.edu.pucgoias.mynd.ui.psicologa.inicio;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.repositorio.PsicologaRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.ui.psicologa.Estado;

/** Início da psicóloga: próxima sessão e o resumo da semana (segunda a domingo). */
public class InicioPsicologaViewModel extends AndroidViewModel {

    private final PsicologaRepository repositorio;
    /** Sucesso com dados null = não há próxima sessão (API respondeu 204). */
    private final MutableLiveData<Estado<SessaoResponse>> proxima = new MutableLiveData<>();
    private final MutableLiveData<Estado<List<SessaoResponse>>> semana = new MutableLiveData<>();

    public InicioPsicologaViewModel(@NonNull Application application) {
        super(application);
        repositorio = new PsicologaRepository(application);
        carregar();
    }

    public LiveData<Estado<SessaoResponse>> getProxima() {
        return proxima;
    }

    public LiveData<Estado<List<SessaoResponse>>> getSemana() {
        return semana;
    }

    public void carregar() {
        proxima.setValue(Estado.carregando());
        repositorio.proximaSessao(new Retorno<SessaoResponse>() {
            @Override
            public void sucesso(SessaoResponse dados) {
                proxima.setValue(Estado.sucesso(dados));
            }

            @Override
            public void erro(String texto) {
                proxima.setValue(Estado.erro(texto));
            }
        });

        LocalDate hoje = LocalDate.now();
        LocalDate segunda = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = segunda.plusDays(6);
        semana.setValue(Estado.carregando());
        repositorio.listarSessoes(null, segunda.toString(), domingo.toString(), "asc", null,
                new Retorno<List<SessaoResponse>>() {
                    @Override
                    public void sucesso(List<SessaoResponse> dados) {
                        semana.setValue(Estado.sucesso(dados));
                    }

                    @Override
                    public void erro(String texto) {
                        semana.setValue(Estado.erro(texto));
                    }
                });
    }
}
