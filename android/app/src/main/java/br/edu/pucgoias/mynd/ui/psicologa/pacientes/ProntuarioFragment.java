package br.edu.pucgoias.mynd.ui.psicologa.pacientes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.databinding.DialogPsiEvolucaoBinding;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.databinding.FragmentPsiProntuarioBinding;
import br.edu.pucgoias.mynd.ui.psicologa.TelaDeLista;
import br.edu.pucgoias.mynd.ui.psicologa.sessoes.SessaoPsicologaAdapter;

/** Prontuário do paciente (US14): sessões, presença e evoluções com a RN04. */
public class ProntuarioFragment extends Fragment implements SessaoPsicologaAdapter.Acoes {

    private static final String ARG_PACIENTE_ID = "pacienteId";
    private static final String ARG_PACIENTE_NOME = "pacienteNome";
    /** Contrato 3.22: texto de 10 a 5000 caracteres. */
    private static final int TEXTO_MINIMO = 10;

    private FragmentPsiProntuarioBinding binding;
    private ProntuarioViewModel viewModel;
    private final SessaoPsicologaAdapter adapter = new SessaoPsicologaAdapter(this, true);

    public ProntuarioFragment() {
        super(R.layout.fragment_psi_prontuario);
    }

    /** Argumentos para abrir esta tela pelo NavController. */
    public static Bundle argumentos(long pacienteId, String nome) {
        Bundle args = new Bundle();
        args.putLong(ARG_PACIENTE_ID, pacienteId);
        args.putString(ARG_PACIENTE_NOME, nome);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentPsiProntuarioBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(ProntuarioViewModel.class);

        Bundle args = requireArguments();
        binding.textNome.setText(args.getString(ARG_PACIENTE_NOME));
        binding.botaoVoltar.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding.listaSessoes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaSessoes.setAdapter(adapter);
        binding.estados.botaoTentarDeNovo.setOnClickListener(v -> viewModel.carregar());

        viewModel.getItens().observe(getViewLifecycleOwner(), estado -> {
            TelaDeLista.mostrar(binding.estados, binding.listaSessoes, estado,
                    getString(R.string.psi_prontuario_vazio));
            adapter.submitList(estado.dados);
        });
        viewModel.getMensagem().observe(getViewLifecycleOwner(), evento -> {
            String texto = evento.pegarSeNaoTratado();
            if (texto != null) {
                Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_LONG).show();
            }
        });
        viewModel.iniciar(args.getLong(ARG_PACIENTE_ID));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ===== Ações dos cards =====

    @Override
    public void marcar(SessaoResponse sessao, StatusSessao status) {
        viewModel.marcar(sessao.id, status);
    }

    @Override
    public void abrir(SessaoResponse sessao) {
        // Já estamos no prontuário.
    }

    @Override
    public void registrarEvolucao(SessaoResponse sessao) {
        abrirFormulario(sessao.id, null);
    }

    @Override
    public void editarEvolucao(EvolucaoDto evolucao) {
        abrirFormulario(evolucao.sessaoId, evolucao);
    }

    @Override
    public void excluirEvolucao(EvolucaoDto evolucao) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.psi_evolucao_excluir_titulo)
                .setMessage(R.string.psi_evolucao_excluir_texto)
                .setNegativeButton(R.string.psi_cancelar, null)
                .setPositiveButton(R.string.psi_excluir, (d, w) -> viewModel.excluirEvolucao(evolucao.id))
                .show();
    }

    /** evolucao == null: nova evolução para a sessão. */
    private void abrirFormulario(long sessaoId, @Nullable EvolucaoDto evolucao) {
        DialogPsiEvolucaoBinding form = DialogPsiEvolucaoBinding.inflate(LayoutInflater.from(requireContext()));
        if (evolucao != null) {
            form.inputTexto.setText(evolucao.texto);
            form.switchCompartilhada.setChecked(evolucao.compartilhada);
        }

        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(evolucao == null ? R.string.psi_registrar_evolucao : R.string.psi_evolucao_editar)
                .setView(form.getRoot())
                .setNegativeButton(R.string.psi_cancelar, null)
                .setPositiveButton(R.string.psi_salvar, null)
                .show();

        // O diálogo só fecha se o texto for válido.
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String texto = form.inputTexto.getText() == null ? "" : form.inputTexto.getText().toString().trim();
            if (texto.length() < TEXTO_MINIMO) {
                form.layoutTexto.setError(getString(R.string.psi_evolucao_erro_curta));
                return;
            }
            viewModel.salvarEvolucao(sessaoId, evolucao == null ? 0 : evolucao.id, texto,
                    form.switchCompartilhada.isChecked());
            dialogo.dismiss();
        });
    }
}
