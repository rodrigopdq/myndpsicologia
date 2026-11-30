package br.edu.pucgoias.mynd.ui.psicologa.disponibilidade;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.time.Duration;
import java.time.LocalTime;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.DisponibilidadeDto;
import br.edu.pucgoias.mynd.databinding.DialogPsiDisponibilidadeBinding;
import br.edu.pucgoias.mynd.databinding.FragmentPsiDisponibilidadeBinding;
import br.edu.pucgoias.mynd.ui.psicologa.TelaDeLista;

/** Tela "Minha disponibilidade" (US05): CRUD das faixas de atendimento. */
public class DisponibilidadeFragment extends Fragment implements DisponibilidadeAdapter.Acoes {

    /** Contrato 3.7: a faixa precisa caber pelo menos uma sessão de 50 minutos. */
    private static final Duration DURACAO_MINIMA = Duration.ofMinutes(50);

    private FragmentPsiDisponibilidadeBinding binding;
    private DisponibilidadeViewModel viewModel;
    private final DisponibilidadeAdapter adapter = new DisponibilidadeAdapter(this);

    public DisponibilidadeFragment() {
        super(R.layout.fragment_psi_disponibilidade);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentPsiDisponibilidadeBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(DisponibilidadeViewModel.class);

        binding.listaFaixas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaFaixas.setAdapter(adapter);
        binding.estados.botaoTentarDeNovo.setOnClickListener(v -> viewModel.carregar());
        binding.botaoNovaFaixa.setOnClickListener(v -> abrirFormulario(null));

        viewModel.getFaixas().observe(getViewLifecycleOwner(), estado -> {
            TelaDeLista.mostrar(binding.estados, binding.listaFaixas, estado,
                    getString(R.string.psi_disp_vazio));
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

    // ===== Ações do card =====

    @Override
    public void editar(DisponibilidadeDto faixa) {
        abrirFormulario(faixa);
    }

    @Override
    public void excluir(DisponibilidadeDto faixa) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.psi_disp_excluir_titulo)
                .setMessage(R.string.psi_disp_excluir_texto)
                .setNegativeButton(R.string.psi_cancelar, null)
                .setPositiveButton(R.string.psi_excluir, (d, w) -> viewModel.excluir(faixa.id))
                .show();
    }

    // ===== Formulário (criar ou editar) =====

    /** faixa == null: nova faixa. */
    private void abrirFormulario(@Nullable DisponibilidadeDto faixa) {
        DialogPsiDisponibilidadeBinding form =
                DialogPsiDisponibilidadeBinding.inflate(LayoutInflater.from(requireContext()));

        String[] dias = DiasDaSemana.nomes(requireContext());
        form.campoDia.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, dias));
        if (faixa != null) {
            form.campoDia.setText(DiasDaSemana.nome(requireContext(), faixa.diaSemana), false);
            form.inputInicio.setText(faixa.horaInicio.toString());
            form.inputFim.setText(faixa.horaFim.toString());
        }
        form.inputInicio.setOnClickListener(v -> escolherHora(form.inputInicio, R.string.psi_disp_inicio));
        form.inputFim.setOnClickListener(v -> escolherHora(form.inputFim, R.string.psi_disp_fim));

        androidx.appcompat.app.AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(faixa == null ? R.string.psi_disp_nova : R.string.psi_disp_editar)
                .setView(form.getRoot())
                .setNegativeButton(R.string.psi_cancelar, null)
                .setPositiveButton(R.string.psi_salvar, null) // o clique é tratado abaixo
                .show();

        // Substitui o clique padrão para o diálogo não fechar quando a validação falha.
        dialogo.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int posicaoDia = java.util.Arrays.asList(dias).indexOf(form.campoDia.getText().toString());
            String inicio = texto(form.inputInicio);
            String fim = texto(form.inputFim);
            if (validar(form, posicaoDia, inicio, fim)) {
                viewModel.salvar(faixa == null ? 0 : faixa.id, DiasDaSemana.CODIGOS[posicaoDia],
                        LocalTime.parse(inicio), LocalTime.parse(fim));
                dialogo.dismiss();
            }
        });
    }

    /** Validação no app para resposta rápida; a API valida de novo (R3). */
    private boolean validar(DialogPsiDisponibilidadeBinding form, int posicaoDia, String inicio, String fim) {
        form.layoutDia.setError(posicaoDia < 0 ? getString(R.string.erro_campo_obrigatorio) : null);
        form.layoutInicio.setError(inicio.isEmpty() ? getString(R.string.erro_campo_obrigatorio) : null);
        form.layoutFim.setError(fim.isEmpty() ? getString(R.string.erro_campo_obrigatorio) : null);
        if (posicaoDia < 0 || inicio.isEmpty() || fim.isEmpty()) {
            return false;
        }
        LocalTime horaInicio = LocalTime.parse(inicio);
        LocalTime horaFim = LocalTime.parse(fim);
        if (!horaInicio.isBefore(horaFim)) {
            form.layoutFim.setError(getString(R.string.psi_disp_erro_ordem));
            return false;
        }
        if (Duration.between(horaInicio, horaFim).compareTo(DURACAO_MINIMA) < 0) {
            form.layoutFim.setError(getString(R.string.psi_disp_erro_curta));
            return false;
        }
        return true;
    }

    private void escolherHora(TextInputEditText campo, int titulo) {
        LocalTime atual = texto(campo).isEmpty() ? LocalTime.of(8, 0) : LocalTime.parse(texto(campo));
        MaterialTimePicker seletor = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(atual.getHour())
                .setMinute(atual.getMinute())
                .setTitleText(titulo)
                .build();
        seletor.addOnPositiveButtonClickListener(v ->
                campo.setText(LocalTime.of(seletor.getHour(), seletor.getMinute()).toString()));
        seletor.show(getChildFragmentManager(), "hora");
    }

    private static String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }
}
