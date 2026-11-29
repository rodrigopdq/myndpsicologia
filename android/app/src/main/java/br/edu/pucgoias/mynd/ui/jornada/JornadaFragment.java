package br.edu.pucgoias.mynd.ui.jornada;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.FragmentJornadaBinding;
import br.edu.pucgoias.mynd.databinding.ItemEvolucaoBinding;

public class JornadaFragment extends Fragment {

    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_CURTO =
            DateTimeFormatter.ofPattern("dd MMM", PORTUGUES);
    private static final DateTimeFormatter FORMATO_MARCO =
            DateTimeFormatter.ofPattern("dd 'de' MMMM", PORTUGUES);

    // Um registro compartilhado pela psicóloga (campos de "evolucoes" no GET /jornada).
    private static final class Marco {
        final LocalDate data;
        final String texto;

        Marco(LocalDate data, String texto) {
            this.data = data;
            this.texto = texto;
        }
    }

    private FragmentJornadaBinding binding;

    public JornadaFragment() {
        super(R.layout.fragment_jornada);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentJornadaBinding.bind(view);
        preencherComDadosDeExemplo();
    }

    // ===== Dados de exemplo (seguem o formato do GET /jornada do contrato) =====

    private void preencherComDadosDeExemplo() {
        LocalDate hoje = LocalDate.now();

        mostrarResumo(6, hoje.minusDays(48), "SEMANAL", hoje.plusDays(5));

        List<Marco> marcos = new ArrayList<>();
        marcos.add(new Marco(hoje.minusDays(2),
                "Trabalhamos a identificação de situações que despertam ansiedade e novas formas de acolher esses momentos."));
        marcos.add(new Marco(hoje.minusDays(9),
                "Pequenas pausas conscientes foram incluídas na rotina como apoio à regulação emocional."));
        marcos.add(new Marco(hoje.minusDays(16),
                "Definimos objetivos terapêuticos e construímos um espaço seguro para o processo."));
        mostrarMarcos(marcos);
    }

    // ===== Preenchimento da tela =====

    private void mostrarResumo(int totalSessoes, @Nullable LocalDate inicioProcesso,
                               @Nullable String frequencia, @Nullable LocalDate proximaSessao) {
        binding.textTotalSessoes.setText(String.valueOf(totalSessoes));
        binding.textInicioProcesso.setText(formatarCurto(inicioProcesso));
        binding.textFrequencia.setText(textoDaFrequencia(frequencia));
        binding.textProximaSessao.setText(formatarCurto(proximaSessao));
    }

    private void mostrarMarcos(List<Marco> marcos) {
        binding.listaMarcos.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();

        for (Marco marco : marcos) {
            ItemEvolucaoBinding item = ItemEvolucaoBinding.inflate(inflater, binding.listaMarcos, true);
            item.textData.setText(FORMATO_MARCO.format(marco.data));
            item.textTexto.setText(marco.texto);
        }

        binding.textVazio.setVisibility(marcos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ===== Utilitários =====

    private String formatarCurto(@Nullable LocalDate data) {
        if (data == null) {
            return getString(R.string.jornada_sem_dado);
        }
        return FORMATO_CURTO.format(data).replace(".", "");
    }

    private String textoDaFrequencia(@Nullable String frequencia) {
        if (frequencia == null) {
            return getString(R.string.jornada_sem_dado);
        }
        switch (frequencia) {
            case "SEMANAL":
                return getString(R.string.frequencia_semanal);
            case "QUINZENAL":
                return getString(R.string.frequencia_quinzenal);
            case "MENSAL":
                return getString(R.string.frequencia_mensal);
            default:
                return getString(R.string.jornada_sem_dado);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}