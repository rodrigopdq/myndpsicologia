package br.edu.pucgoias.mynd.ui.psicologa.sessoes;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.databinding.FragmentPsiSessoesBinding;
import br.edu.pucgoias.mynd.ui.psicologa.TelaDeLista;
import br.edu.pucgoias.mynd.ui.psicologa.pacientes.ProntuarioFragment;

/** Aba Sessões da psicóloga. */
public class SessoesPsicologaFragment extends Fragment implements SessaoPsicologaAdapter.Acoes {

    private FragmentPsiSessoesBinding binding;
    private SessoesPsicologaViewModel viewModel;
    private final SessaoPsicologaAdapter adapter = new SessaoPsicologaAdapter(this, false);

    public SessoesPsicologaFragment() {
        super(R.layout.fragment_psi_sessoes);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentPsiSessoesBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(SessoesPsicologaViewModel.class);

        binding.listaSessoes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaSessoes.setAdapter(adapter);
        binding.estados.botaoTentarDeNovo.setOnClickListener(v -> viewModel.carregar());

        binding.grupoFiltros.setOnCheckedStateChangeListener((grupo, ids) -> {
            int id = ids.get(0);
            if (id == R.id.chipRealizadas) {
                viewModel.filtrar(StatusSessao.REALIZADA);
            } else if (id == R.id.chipFaltas) {
                viewModel.filtrar(StatusSessao.FALTA);
            } else if (id == R.id.chipTodas) {
                viewModel.filtrar(null);
            } else {
                viewModel.filtrar(StatusSessao.AGENDADA);
            }
        });

        viewModel.getSessoes().observe(getViewLifecycleOwner(), estado -> {
            TelaDeLista.mostrar(binding.estados, binding.listaSessoes, estado,
                    getString(R.string.psi_sessoes_vazio));
            adapter.submitList(estado.dados);
        });
        viewModel.getMensagem().observe(getViewLifecycleOwner(), evento -> {
            String texto = evento.pegarSeNaoTratado();
            if (texto != null) {
                Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void marcar(SessaoResponse sessao, StatusSessao status) {
        viewModel.marcar(sessao.id, status);
    }

    @Override
    public void abrir(SessaoResponse sessao) {
        NavHostFragment.findNavController(this).navigate(R.id.prontuarioFragment,
                ProntuarioFragment.argumentos(sessao.paciente.id, sessao.paciente.nome));
    }

    // No modo lista estas ações não aparecem (ficam no prontuário).
    @Override
    public void registrarEvolucao(SessaoResponse sessao) {
        abrir(sessao);
    }

    @Override
    public void editarEvolucao(EvolucaoDto evolucao) {
    }

    @Override
    public void excluirEvolucao(EvolucaoDto evolucao) {
    }
}
