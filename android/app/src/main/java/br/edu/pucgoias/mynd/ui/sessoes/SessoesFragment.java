package br.edu.pucgoias.mynd.ui.sessoes;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.FragmentSessoesBinding;
import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.domain.StatusSessao;

public class SessoesFragment extends Fragment {

    private static final int DURACAO_SESSAO_MINUTOS = 50;

    private enum Filtro { TODAS, AGENDADAS, REALIZADAS, CANCELADAS }

    private FragmentSessoesBinding binding;
    private final SessoesAdapter adapter = new SessoesAdapter();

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

        binding.listaSessoes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaSessoes.setAdapter(adapter);

        configurarFiltros();
        configurarOrdenacao();

        todasAsSessoes = criarSessoesDeExemplo();
        atualizarLista();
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

    // ===== Dados de exemplo (serão substituídos pela API) =====

    private List<Sessao> criarSessoesDeExemplo() {
        LocalDate hoje = LocalDate.now();
        List<Sessao> sessoes = new ArrayList<>();
        sessoes.add(sessao(1, hoje.plusDays(5), 15, 30, "Dra. Ana Beatriz", StatusSessao.AGENDADA));
        sessoes.add(sessao(2, hoje.plusDays(12), 10, 0, "Dra. Ana Beatriz", StatusSessao.AGENDADA));
        sessoes.add(sessao(3, hoje.minusDays(2), 15, 30, "Dra. Ana Beatriz", StatusSessao.REALIZADA));
        sessoes.add(sessao(4, hoje.minusDays(9), 15, 30, "Dra. Ana Beatriz", StatusSessao.REALIZADA));
        sessoes.add(sessao(5, hoje.minusDays(16), 14, 0, "Dr. Lucas Almeida", StatusSessao.CANCELAMENTO_TARDIO));
        sessoes.add(sessao(6, hoje.minusDays(23), 15, 30, "Dra. Ana Beatriz", StatusSessao.FALTA));
        sessoes.add(sessao(7, hoje.minusDays(30), 9, 0, "Dr. Lucas Almeida", StatusSessao.CANCELADA));
        return sessoes;
    }

    private Sessao sessao(long id, LocalDate data, int hora, int minuto,
                          String psicologa, StatusSessao status) {
        LocalDateTime inicio = LocalDateTime.of(data, LocalTime.of(hora, minuto));
        return new Sessao(id, inicio, inicio.plusMinutes(DURACAO_SESSAO_MINUTOS), psicologa, status);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}