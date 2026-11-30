package br.edu.pucgoias.mynd.ui.jornada;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.JornadaResponse;
import br.edu.pucgoias.mynd.data.repositorio.PacienteRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.databinding.FragmentJornadaBinding;
import br.edu.pucgoias.mynd.databinding.ItemEvolucaoBinding;

public class JornadaFragment extends Fragment {

    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_CURTO =
            DateTimeFormatter.ofPattern("dd MMM", PORTUGUES);
    private static final DateTimeFormatter FORMATO_MARCO =
            DateTimeFormatter.ofPattern("dd 'de' MMMM", PORTUGUES);

    private FragmentJornadaBinding binding;
    private PacienteRepository repositorio;

    public JornadaFragment() {
        super(R.layout.fragment_jornada);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentJornadaBinding.bind(view);
        repositorio = new PacienteRepository(requireContext());
        carregarJornada();
    }

    // ===== Busca na API =====

    private void carregarJornada() {
        mostrarCarregando();
        repositorio.jornada(new Retorno<>() {
            @Override
            public void sucesso(JornadaResponse jornada) {
                if (binding == null || jornada == null) {
                    return;
                }
                LocalDate proxima = jornada.proximaSessao == null
                        ? null
                        : jornada.proximaSessao.toLocalDate();
                mostrarResumo(jornada.totalSessoes, jornada.inicioProcesso, jornada.frequencia, proxima);
                mostrarMarcos(jornada.evolucoes);
            }

            @Override
            public void erro(String mensagem) {
                if (binding == null) {
                    return;
                }
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.acao_tentar_de_novo, v -> carregarJornada())
                        .show();
            }
        });
    }

    /** Enquanto a resposta não chega, mostra "—" em vez de números de exemplo. */
    private void mostrarCarregando() {
        String semDado = getString(R.string.jornada_sem_dado);
        binding.textTotalSessoes.setText(semDado);
        binding.textInicioProcesso.setText(semDado);
        binding.textFrequencia.setText(semDado);
        binding.textProximaSessao.setText(semDado);
        binding.listaMarcos.removeAllViews();
        binding.textVazio.setVisibility(View.GONE);
    }

    // ===== Preenchimento da tela =====

    private void mostrarResumo(int totalSessoes, @Nullable LocalDate inicioProcesso,
                               @Nullable String frequencia, @Nullable LocalDate proximaSessao) {
        binding.textTotalSessoes.setText(String.valueOf(totalSessoes));
        binding.textInicioProcesso.setText(formatarCurto(inicioProcesso));
        binding.textFrequencia.setText(textoDaFrequencia(frequencia));
        binding.textProximaSessao.setText(formatarCurto(proximaSessao));
    }

    /** RN04: a API já manda só as evoluções compartilhadas, da mais recente para a mais antiga. */
    private void mostrarMarcos(@Nullable List<JornadaResponse.Evolucao> evolucoes) {
        binding.listaMarcos.removeAllViews();
        boolean vazia = evolucoes == null || evolucoes.isEmpty();
        binding.textVazio.setVisibility(vazia ? View.VISIBLE : View.GONE);
        if (vazia) {
            return;
        }

        LayoutInflater inflater = getLayoutInflater();
        for (JornadaResponse.Evolucao evolucao : evolucoes) {
            ItemEvolucaoBinding item = ItemEvolucaoBinding.inflate(inflater, binding.listaMarcos, true);
            item.textData.setText(FORMATO_MARCO.format(evolucao.dataSessao));
            item.textTexto.setText(evolucao.texto);
        }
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