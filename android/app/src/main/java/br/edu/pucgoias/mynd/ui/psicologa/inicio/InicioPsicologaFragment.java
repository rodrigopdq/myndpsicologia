package br.edu.pucgoias.mynd.ui.psicologa.inicio;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.databinding.FragmentPsiInicioBinding;
import br.edu.pucgoias.mynd.ui.auth.LoginActivity;
import br.edu.pucgoias.mynd.ui.psicologa.Estado;
import br.edu.pucgoias.mynd.ui.psicologa.Formatos;

/** Aba Início da psicóloga. */
public class InicioPsicologaFragment extends Fragment {

    private FragmentPsiInicioBinding binding;
    private InicioPsicologaViewModel viewModel;

    public InicioPsicologaFragment() {
        super(R.layout.fragment_psi_inicio);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentPsiInicioBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(InicioPsicologaViewModel.class);

        String nome = new UsuarioLogado(requireContext()).getNome();
        binding.textSaudacao.setText(getString(R.string.psi_inicio_saudacao, nome == null ? "" : nome));
        binding.botaoSair.setOnClickListener(v -> sair());
        binding.botaoAtualizar.setOnClickListener(v -> viewModel.carregar());

        viewModel.getProxima().observe(getViewLifecycleOwner(), this::mostrarProxima);
        viewModel.getSemana().observe(getViewLifecycleOwner(), this::mostrarSemana);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void mostrarProxima(Estado<SessaoResponse> estado) {
        if (estado.tipo == Estado.Tipo.CARREGANDO) {
            binding.textProximaPaciente.setText(R.string.psi_carregando);
            binding.textProximaQuando.setText(null);
        } else if (estado.tipo == Estado.Tipo.ERRO) {
            binding.textProximaPaciente.setText(estado.mensagem);
            binding.textProximaQuando.setText(null);
        } else if (estado.dados == null) {
            binding.textProximaPaciente.setText(R.string.psi_inicio_sem_proxima);
            binding.textProximaQuando.setText(null);
        } else {
            SessaoResponse s = estado.dados;
            binding.textProximaPaciente.setText(s.paciente.nome);
            binding.textProximaQuando.setText(Formatos.capitalizar(Formatos.diaEHora(s.inicio)));
        }
    }

    /** Resumo da semana (visão consolidada, R9). */
    private void mostrarSemana(Estado<List<SessaoResponse>> estado) {
        if (estado.tipo != Estado.Tipo.SUCESSO) {
            binding.textSemanaAgendadas.setText("–");
            binding.textSemanaRealizadas.setText("–");
            binding.textSemanaFaltas.setText("–");
            return;
        }
        int agendadas = 0;
        int realizadas = 0;
        int faltas = 0;
        for (SessaoResponse s : estado.dados) {
            if (StatusSessao.AGENDADA.equals(s.status)) {
                agendadas++;
            } else if (StatusSessao.REALIZADA.equals(s.status)) {
                realizadas++;
            } else if (StatusSessao.FALTA.equals(s.status)) {
                faltas++;
            }
        }
        binding.textSemanaAgendadas.setText(String.valueOf(agendadas));
        binding.textSemanaRealizadas.setText(String.valueOf(realizadas));
        binding.textSemanaFaltas.setText(String.valueOf(faltas));
    }

    /** Apaga o token e volta ao login, sem deixar voltar pelo botão "voltar". */
    private void sair() {
        new UsuarioLogado(requireContext()).sair();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
