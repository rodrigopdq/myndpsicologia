package br.edu.pucgoias.mynd.ui.agenda;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.DiaHorariosResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.PsicologaResponse;
import br.edu.pucgoias.mynd.data.repositorio.PacienteRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.databinding.FragmentAgendaBinding;
import br.edu.pucgoias.mynd.databinding.ItemDiaBinding;
import br.edu.pucgoias.mynd.databinding.ItemHorarioBinding;
import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.lembrete.Lembretes;

public class AgendaFragment extends Fragment {

    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    /** As sessões são marcadas no horário de Brasília (contrato 1.4). */
    private static final ZoneId FUSO_DO_NEGOCIO = ZoneId.of("America/Sao_Paulo");
    private static final int MEIO_DIA = 12;

    private static final DateTimeFormatter FORMATO_MES_ANO =
            DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PORTUGUES);
    private static final DateTimeFormatter FORMATO_DATA_RESUMO =
            DateTimeFormatter.ofPattern("dd 'de' MMMM, yyyy", PORTUGUES);
    private static final DateTimeFormatter FORMATO_DIA_MES = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private FragmentAgendaBinding binding;
    private List<ItemDiaBinding> dias;
    private PacienteRepository repositorio;

    private final LocalDate hoje = LocalDate.now(FUSO_DO_NEGOCIO);
    private final LocalDate inicioDaSemanaAtual =
            hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
    private LocalDate inicioDaSemanaExibida = inicioDaSemanaAtual;
    private LocalDate diaSelecionado = hoje;
    private String horarioSelecionado;

    /** Psicóloga escolhida nos chips do topo. */
    private PsicologaResponse psicologa;
    /** Horários livres da semana exibida, por dia, da psicóloga escolhida. */
    private final Map<LocalDate, DiaHorariosResponse> horariosDaSemana = new HashMap<>();
    private boolean enviando;

    public AgendaFragment() {
        super(R.layout.fragment_agenda);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentAgendaBinding.bind(view);
        repositorio = new PacienteRepository(requireContext());
        dias = List.of(binding.dia1, binding.dia2, binding.dia3, binding.dia4,
                binding.dia5, binding.dia6, binding.dia7);

        configurarCliques();
        atualizarSemana();
        carregarPsicologas();
    }

    // ===== Busca na API =====

    private void carregarPsicologas() {
        mostrarCarregandoHorarios(true);
        repositorio.listarPsicologas(new Retorno<>() {
            @Override
            public void sucesso(List<PsicologaResponse> psicologas) {
                if (binding == null) {
                    return;
                }
                if (psicologas.isEmpty()) {
                    mostrarCarregandoHorarios(false);
                    mostrarAviso(getString(R.string.agenda_sem_psicologa));
                    return;
                }
                criarChipsDePsicologas(psicologas);
            }

            @Override
            public void erro(String mensagem) {
                if (binding == null) {
                    return;
                }
                mostrarCarregandoHorarios(false);
                mostrarErro(mensagem, () -> carregarPsicologas());
            }
        });
    }

    /** Uma chamada por semana; trocar de dia só filtra o que já veio. */
    private void carregarHorariosDaSemana() {
        if (psicologa == null) {
            return;
        }
        LocalDate semanaPedida = inicioDaSemanaExibida;
        long psicologaPedida = psicologa.id;
        LocalDate inicio = semanaPedida.isBefore(hoje) ? hoje : semanaPedida;
        LocalDate fim = semanaPedida.plusDays(6);

        mostrarCarregandoHorarios(true);
        repositorio.horariosLivres(psicologaPedida, inicio, fim, new Retorno<>() {
            @Override
            public void sucesso(List<DiaHorariosResponse> diasLivres) {
                if (binding == null || respostaVelha(semanaPedida, psicologaPedida)) {
                    return;
                }
                horariosDaSemana.clear();
                for (DiaHorariosResponse dia : diasLivres) {
                    horariosDaSemana.put(dia.data, dia);
                }
                mostrarCarregandoHorarios(false);
                mostrarHorariosDoDia();
            }

            @Override
            public void erro(String mensagem) {
                if (binding == null || respostaVelha(semanaPedida, psicologaPedida)) {
                    return;
                }
                mostrarCarregandoHorarios(false);
                mostrarErro(mensagem, () -> carregarHorariosDaSemana());
            }
        });
    }

    /** A pessoa trocou de semana ou de psicóloga enquanto esperava: ignora a resposta antiga. */
    private boolean respostaVelha(LocalDate semanaPedida, long psicologaPedida) {
        return !semanaPedida.equals(inicioDaSemanaExibida)
                || psicologa == null || psicologa.id != psicologaPedida;
    }

    private void confirmarAgendamento() {
        if (psicologa == null || horarioSelecionado == null || enviando) {
            return;
        }
        LocalDate dia = diaSelecionado;
        LocalTime hora = LocalTime.parse(horarioSelecionado);
        OffsetDateTime inicio = LocalDateTime.of(dia, hora).atZone(FUSO_DO_NEGOCIO).toOffsetDateTime();

        enviando = true;
        atualizarResumo();
        repositorio.agendar(psicologa.id, inicio, new Retorno<>() {
            @Override
            public void sucesso(Sessao sessao) {
                if (binding == null) {
                    return;
                }
                enviando = false;
                Lembretes.agendar(requireContext(), sessao);
                Snackbar.make(binding.getRoot(), getString(R.string.agenda_sessao_agendada,
                        FORMATO_DIA_MES.format(dia), FORMATO_HORA.format(hora)), Snackbar.LENGTH_LONG).show();
                carregarHorariosDaSemana(); // o horário agendado sai da lista
            }

            @Override
            public void erro(String mensagem) {
                if (binding == null) {
                    return;
                }
                enviando = false;
                // Ex.: o horário foi ocupado por outra pessoa agora (RN01 conferida pela API).
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_LONG).show();
                carregarHorariosDaSemana();
            }
        });
    }

    // ===== Escolha da psicóloga =====

    private void criarChipsDePsicologas(List<PsicologaResponse> psicologas) {
        binding.grupoPsicologas.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        for (PsicologaResponse item : psicologas) {
            Chip chip = ItemHorarioBinding.inflate(inflater, binding.grupoPsicologas, false).getRoot();
            chip.setId(View.generateViewId());
            chip.setText(item.nome);
            chip.setOnCheckedChangeListener((botao, marcado) -> {
                if (marcado) {
                    selecionarPsicologa(item);
                }
            });
            binding.grupoPsicologas.addView(chip);
        }
        // Começa com a primeira; o paciente troca tocando em outro nome.
        ((Chip) binding.grupoPsicologas.getChildAt(0)).setChecked(true);
    }

    private void selecionarPsicologa(PsicologaResponse escolhida) {
        psicologa = escolhida;
        binding.textNomePsicologa.setText(escolhida.nome);
        binding.textAbordagem.setText(escolhida.abordagem);
        horariosDaSemana.clear();
        carregarHorariosDaSemana();
    }

    // ===== Configuração =====

    private void configurarCliques() {
        binding.botaoSemanaAnterior.setOnClickListener(v -> mudarSemana(-1));
        binding.botaoProximaSemana.setOnClickListener(v -> mudarSemana(1));
        binding.botaoConfirmar.setOnClickListener(v -> confirmarAgendamento());
    }

    // ===== Ações do usuário =====

    private void mudarSemana(int semanas) {
        inicioDaSemanaExibida = inicioDaSemanaExibida.plusWeeks(semanas);
        diaSelecionado = inicioDaSemanaExibida.isBefore(hoje) ? hoje : inicioDaSemanaExibida;
        horariosDaSemana.clear();
        atualizarSemana();
        carregarHorariosDaSemana();
    }

    private void selecionarDia(LocalDate data) {
        diaSelecionado = data;
        atualizarSemana();
        mostrarHorariosDoDia();
    }

    // ===== Horários do dia =====

    private void mostrarHorariosDoDia() {
        limparHorarios();
        DiaHorariosResponse dia = horariosDaSemana.get(diaSelecionado);

        if (dia != null && dia.feriado) {
            mostrarAviso(getString(R.string.agenda_feriado));
            return;
        }
        if (dia == null || dia.horarios == null || dia.horarios.isEmpty()) {
            mostrarAviso(getString(R.string.agenda_sem_horarios));
            return;
        }

        List<String> manha = new ArrayList<>();
        List<String> tarde = new ArrayList<>();
        for (String horario : dia.horarios) {
            (LocalTime.parse(horario).getHour() < MEIO_DIA ? manha : tarde).add(horario);
        }

        binding.textAvisoHorarios.setVisibility(View.GONE);
        binding.textManha.setVisibility(manha.isEmpty() ? View.GONE : View.VISIBLE);
        binding.textTarde.setVisibility(tarde.isEmpty() ? View.GONE : View.VISIBLE);
        adicionarChips(binding.grupoManha, manha, binding.grupoTarde);
        adicionarChips(binding.grupoTarde, tarde, binding.grupoManha);
    }

    private void adicionarChips(ChipGroup grupo, List<String> horarios, ChipGroup outroGrupo) {
        LayoutInflater inflater = getLayoutInflater();
        for (String horario : horarios) {
            Chip chip = ItemHorarioBinding.inflate(inflater, grupo, false).getRoot();
            chip.setId(View.generateViewId());
            chip.setText(horario);
            chip.setOnCheckedChangeListener((botao, marcado) -> {
                if (marcado) {
                    horarioSelecionado = horario;
                    outroGrupo.clearCheck();
                } else if (horario.equals(horarioSelecionado)) {
                    horarioSelecionado = null;
                }
                atualizarResumo();
            });
            grupo.addView(chip);
        }
    }

    private void limparHorarios() {
        horarioSelecionado = null;
        binding.grupoManha.removeAllViews();
        binding.grupoTarde.removeAllViews();
        atualizarResumo();
    }

    // ===== Estados da tela =====

    private void mostrarCarregandoHorarios(boolean carregando) {
        binding.progressoHorarios.setVisibility(carregando ? View.VISIBLE : View.GONE);
        if (carregando) {
            limparHorarios();
            binding.textAvisoHorarios.setVisibility(View.GONE);
            binding.textManha.setVisibility(View.GONE);
            binding.textTarde.setVisibility(View.GONE);
        }
    }

    /** Sem horários, feriado ou sem psicóloga: esconde os grupos e mostra o texto. */
    private void mostrarAviso(String texto) {
        binding.textManha.setVisibility(View.GONE);
        binding.textTarde.setVisibility(View.GONE);
        binding.textAvisoHorarios.setText(texto);
        binding.textAvisoHorarios.setVisibility(View.VISIBLE);
    }

    private void mostrarErro(String mensagem, Runnable tentarDeNovo) {
        mostrarAviso(mensagem);
        Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.acao_tentar_de_novo, v -> tentarDeNovo.run())
                .show();
    }

    // ===== Atualização da semana e do resumo =====

    private void atualizarSemana() {
        binding.textMesAno.setText(capitalizar(FORMATO_MES_ANO.format(diaSelecionado)));
        binding.botaoSemanaAnterior.setEnabled(inicioDaSemanaExibida.isAfter(inicioDaSemanaAtual));

        for (int i = 0; i < dias.size(); i++) {
            LocalDate data = inicioDaSemanaExibida.plusDays(i);
            ItemDiaBinding dia = dias.get(i);
            boolean jaPassou = data.isBefore(hoje);

            dia.textDiaSemana.setText(nomeCurtoDoDia(data));
            dia.textDiaNumero.setText(String.valueOf(data.getDayOfMonth()));
            dia.getRoot().setEnabled(!jaPassou);
            dia.getRoot().setAlpha(jaPassou ? 0.4f : 1f);
            dia.getRoot().setChecked(data.equals(diaSelecionado));
            dia.getRoot().setOnClickListener(v -> selecionarDia(data));
        }

        atualizarResumo();
    }

    private void atualizarResumo() {
        binding.textResumoData.setText(FORMATO_DATA_RESUMO.format(diaSelecionado));

        boolean temHorario = horarioSelecionado != null;
        binding.textResumoHorario.setText(temHorario
                ? getString(R.string.agenda_horario_formato, horarioSelecionado)
                : getString(R.string.agenda_selecione_horario));

        boolean podeConfirmar = temHorario && psicologa != null && !enviando;
        binding.botaoConfirmar.setEnabled(podeConfirmar);
        binding.botaoConfirmar.setAlpha(podeConfirmar ? 1f : 0.5f);
    }

    // ===== Utilitários de texto =====

    private String nomeCurtoDoDia(LocalDate data) {
        String nome = data.getDayOfWeek().getDisplayName(TextStyle.SHORT, PORTUGUES);
        return capitalizar(nome.replace(".", ""));
    }

    private String capitalizar(String texto) {
        return texto.substring(0, 1).toUpperCase(PORTUGUES) + texto.substring(1);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}