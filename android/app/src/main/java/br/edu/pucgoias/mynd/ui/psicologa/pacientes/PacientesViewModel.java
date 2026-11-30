package br.edu.pucgoias.mynd.ui.psicologa.pacientes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.PacienteResumoDto;
import br.edu.pucgoias.mynd.data.repositorio.PsicologaRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.ui.psicologa.Estado;

/** Aba Pacientes: quem tem ou teve sessão com a psicóloga, com busca por nome (R9). */
public class PacientesViewModel extends AndroidViewModel {

    private final PsicologaRepository repositorio;
    private final MutableLiveData<Estado<List<PacienteResumoDto>>> pacientes = new MutableLiveData<>();
    private String busca;

    public PacientesViewModel(@NonNull Application application) {
        super(application);
        repositorio = new PsicologaRepository(application);
        carregar();
    }

    public LiveData<Estado<List<PacienteResumoDto>>> getPacientes() {
        return pacientes;
    }

    public void buscar(String texto) {
        String nova = texto == null || texto.trim().isEmpty() ? null : texto.trim();
        if (nova == null ? busca == null : nova.equals(busca)) {
            return; // nada mudou
        }
        busca = nova;
        carregar();
    }

    public void carregar() {
        pacientes.setValue(Estado.carregando());
        repositorio.listarPacientes(busca, new Retorno<List<PacienteResumoDto>>() {
            @Override
            public void sucesso(List<PacienteResumoDto> dados) {
                pacientes.setValue(Estado.sucesso(dados));
            }

            @Override
            public void erro(String texto) {
                pacientes.setValue(Estado.erro(texto));
            }
        });
    }
}
