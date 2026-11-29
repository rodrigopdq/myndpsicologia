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
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.FragmentAgendaBinding;
import br.edu.pucgoias.mynd.databinding.ItemDiaBinding;
import br.edu.pucgoias.mynd.databinding.ItemHorarioBinding;

public class AgendaFragment extends Fragment {

    // Horários de exemplo. Depois virão da API (disponibilidade da psicóloga, RN01).
    private static final List<String> HORARIOS_MANHA = List.of("09:00", "10:00", "11:30");
    private static final List<String> HORARIOS_TARDE = List.of("14:00", "15:30", "17:00", "18:30");

    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_MES_ANO =
            DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PORTUGUES);
    private static final DateTimeFormatter FORMATO_DATA_RESUMO =
            DateTimeFormatter.ofPattern("dd 'de' MMMM, yyyy", PORTUGUES);

    private FragmentAgendaBinding binding;
    private List<ItemDiaBinding> dias;

    private final LocalDate hoje = LocalDate.now();
    private final LocalDate inicioDaSemanaAtual =
            hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
    private LocalDate inicioDaSemanaExibida = inicioDaSemanaAtual;
    private LocalDate diaSelecionado = hoje;
    private String horarioSelecionado;

    public AgendaFragment() {
        super(R.layout.fragment_agenda);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentAgendaBinding.bind(view);
        dias = List.of(binding.dia1, binding.dia2, binding.dia3, binding.dia4,
                binding.dia5, binding.dia6, binding.dia7);

        criarChipsDeHorario();
        configurarCliques();
        atualizarSemana();
    }

    // ===== Configuração inicial =====

    private void criarChipsDeHorario() {
        adicionarChips(binding.grupoManha, HORARIOS_MANHA, binding.grupoTarde);
        adicionarChips(binding.grupoTarde, HORARIOS_TARDE, binding.grupoManha);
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

    private void configurarCliques() {
        binding.botaoSemanaAnterior.setOnClickListener(v -> mudarSemana(-1));
        binding.botaoProximaSemana.setOnClickListener(v -> mudarSemana(1));
        binding.botaoConfirmar.setOnClickListener(v ->
                Snackbar.make(binding.getRoot(), R.string.agenda_confirmado_exemplo,
                        Snackbar.LENGTH_LONG).show());
    }

    // ===== Ações do usuário =====

    private void mudarSemana(int semanas) {
        inicioDaSemanaExibida = inicioDaSemanaExibida.plusWeeks(semanas);
        diaSelecionado = inicioDaSemanaExibida.isBefore(hoje) ? hoje : inicioDaSemanaExibida;
        limparHorario();
        atualizarSemana();
    }

    private void selecionarDia(LocalDate data) {
        diaSelecionado = data;
        limparHorario();
        atualizarSemana();
    }

    private void limparHorario() {
        horarioSelecionado = null;
        binding.grupoManha.clearCheck();
        binding.grupoTarde.clearCheck();
    }

    // ===== Atualização da tela =====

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
        binding.botaoConfirmar.setEnabled(temHorario);
        binding.botaoConfirmar.setAlpha(temHorario ? 1f : 0.5f);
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