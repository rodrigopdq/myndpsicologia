package br.edu.pucgoias.mynd.ui.sessoes;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.repositorio.PacienteRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.databinding.FragmentSessoesBinding;
import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.domain.StatusSessao;

public class SessoesFragment extends Fragment {

    private enum Filtro { TODAS, AGENDADAS, REALIZADAS, CANCELADAS }

    private FragmentSessoesBinding binding;
    private final SessoesAdapter adapter = new SessoesAdapter();
    private PacienteRepository repositorio;

    private List<Sessao> todasAsSessoes = new ArrayList<>();
    private Filtro filtroAtual = Filtro.TODAS;
    private boolean maisRecentesPrimeiro = true;

    public SessoesFragment() {
        super(R.layout.fragment_sessoes);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentSessoesBinding.bind(view);
        repositorio = new PacienteRepository(requireContext());

        binding.listaSessoes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaSessoes.setAdapter(adapter);

        configurarFiltros();
        configurarOrdenacao();
        carregarSessoes();
    }

    // ===== Busca na API =====

    /** Busca todas as sessões; filtro e ordenação são feitos aqui na tela. */
    private void carregarSessoes() {
        mostrarCarregando(true);
        repositorio.listarSessoes(new Retorno<>() {
            @Override
            public void sucesso(List<Sessao> sessoes) {
                if (binding == null) {
                    return; // a pessoa saiu da tela antes da resposta
                }
                mostrarCarregando(false);
                todasAsSessoes = sessoes;
                atualizarLista();
            }

            @Override
            public void erro(String mensagem) {
                if (binding == null) {
                    return;
                }
                mostrarCarregando(false);
                atualizarLista();
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.acao_tentar_de_novo, v -> carregarSessoes())
                        .show();
            }
        });
    }

    private void mostrarCarregando(boolean carregando) {
        binding.progressoSessoes.setVisibility(carregando ? View.VISIBLE : View.GONE);
        if (carregando) {
            binding.listaSessoes.setVisibility(View.GONE);
            binding.estadoVazio.setVisibility(View.GONE);
        }
    }

    // ===== Configuração =====

    private void configurarFiltros() {
        binding.grupoFiltros.setOnCheckedStateChangeListener((grupo, idsMarcados) -> {
            int idMarcado = idsMarcados.get(0);
            if (idMarcado == R.id.chipAgendadas) {
                filtroAtual = Filtro.AGENDADAS;
            } else if (idMarcado == R.id.chipRealizadas) {
                filtroAtual = Filtro.REALIZADAS;
            } else if (idMarcado == R.id.chipCanceladas) {
                filtroAtual = Filtro.CANCELADAS;
            } else {
                filtroAtual = Filtro.TODAS;
            }
            atualizarLista();
        });
    }

    private void configurarOrdenacao() {
        binding.botaoOrdem.setOnClickListener(v -> {
            maisRecentesPrimeiro = !maisRecentesPrimeiro;
            binding.botaoOrdem.setText(maisRecentesPrimeiro
                    ? R.string.sessoes_ordem_recentes
                    : R.string.sessoes_ordem_antigas);
            atualizarLista();
        });
    }

    // ===== Filtro, ordenação e estado vazio =====

    private void atualizarLista() {
        Comparator<Sessao> porData = Comparator.comparing(Sessao::getInicio);
        if (maisRecentesPrimeiro) {
            porData = porData.reversed();
        }

        List<Sessao> visiveis = todasAsSessoes.stream()
                .filter(this::passaNoFiltro)
                .sorted(porData)
                .collect(Collectors.toList());

        adapter.submitList(visiveis);

        boolean vazia = visiveis.isEmpty();
        binding.estadoVazio.setVisibility(vazia ? View.VISIBLE : View.GONE);
        binding.listaSessoes.setVisibility(vazia ? View.GONE : View.VISIBLE);
    }

    private boolean passaNoFiltro(Sessao sessao) {
        StatusSessao status = sessao.getStatus();
        switch (filtroAtual) {
            case AGENDADAS:
                return status == StatusSessao.AGENDADA;
            case REALIZADAS:
                return status == StatusSessao.REALIZADA;
            case CANCELADAS:
                return status.ehCancelamento();
            default:
                return true;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}