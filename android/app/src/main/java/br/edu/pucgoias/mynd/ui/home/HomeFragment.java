package br.edu.pucgoias.mynd.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.snackbar.Snackbar;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.data.repositorio.PacienteRepository;
import br.edu.pucgoias.mynd.data.repositorio.Retorno;
import br.edu.pucgoias.mynd.databinding.FragmentHomeBinding;
import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.lembrete.Lembretes;
import br.edu.pucgoias.mynd.ui.auth.LoginActivity;

public class HomeFragment extends Fragment {

    private static final int INICIO_TARDE = 12;
    private static final int INICIO_NOITE = 18;
    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private FragmentHomeBinding binding;
    private PacienteRepository repositorio;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentHomeBinding.bind(view);
        repositorio = new PacienteRepository(requireContext());

        mostrarSaudacao();
        configurarCliques();
        carregarProximaSessao();
    }

    // ===== Saudação =====

    /** "Boa tarde, Maurício." com o primeiro nome de quem está logado. */
    private void mostrarSaudacao() {
        String nome = new UsuarioLogado(requireContext()).getNome();
        if (nome == null || nome.trim().isEmpty()) {
            return; // mantém o texto padrão do layout
        }
        String primeiroNome = nome.trim().split("\\s+")[0];
        binding.textSaudacao.setText(getString(saudacaoDoMomento(), primeiroNome));
    }

    @StringRes
    private int saudacaoDoMomento() {
        int hora = LocalTime.now().getHour();
        if (hora < INICIO_TARDE) {
            return R.string.home_saudacao_dia;
        }
        if (hora < INICIO_NOITE) {
            return R.string.home_saudacao_tarde;
        }
        return R.string.home_saudacao_noite;
    }

    // ===== Próxima sessão =====

    private void carregarProximaSessao() {
        // Esconde o card de exemplo do layout até os dados reais chegarem.
        binding.cardProximaSessao.setVisibility(View.GONE);
        binding.textSemProxima.setVisibility(View.GONE);

        repositorio.proximaSessao(new Retorno<>() {
            @Override
            public void sucesso(Sessao sessao) {
                if (binding == null) {
                    return;
                }
                if (sessao == null) {
                    binding.textSemProxima.setVisibility(View.VISIBLE); // API respondeu 204
                } else {
                    mostrarProximaSessao(sessao);
                }
            }

            @Override
            public void erro(String mensagem) {
                if (binding == null) {
                    return;
                }
                Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.acao_tentar_de_novo, v -> carregarProximaSessao())
                        .show();
            }
        });
    }

    private void mostrarProximaSessao(Sessao sessao) {
        String mes = sessao.getInicio().getMonth().getDisplayName(TextStyle.SHORT, PORTUGUES);
        String diaSemana = sessao.getInicio().getDayOfWeek().getDisplayName(TextStyle.FULL, PORTUGUES);

        binding.textMes.setText(mes.replace(".", "").toUpperCase(PORTUGUES));
        binding.textDia.setText(String.format(PORTUGUES, "%02d", sessao.getInicio().getDayOfMonth()));
        binding.textDiaSemana.setText(capitalizar(diaSemana.replace("-feira", "")));
        binding.textNomePsicologa.setText(sessao.getNomePsicologa());
        binding.textCrp.setText(getString(R.string.home_crp_formato, sessao.getCrpPsicologa()));
        binding.textHorario.setText(getString(R.string.sessoes_horario_formato,
                FORMATO_HORA.format(sessao.getInicio()), FORMATO_HORA.format(sessao.getFim())));
        binding.cardProximaSessao.setVisibility(View.VISIBLE);
    }

    // ===== Cliques =====

    private void configurarCliques() {
        binding.botaoVerAgenda.setOnClickListener(v -> abrirAba(R.id.agendaFragment));
        binding.atalhoAgendar.setOnClickListener(v -> abrirAba(R.id.agendaFragment));
        binding.atalhoSessoes.setOnClickListener(v -> abrirAba(R.id.sessoesFragment));
        binding.atalhoJornada.setOnClickListener(v -> abrirAba(R.id.jornadaFragment));
        // Videochamada fica para a próxima versão; o botão mostra o objetivo do app.
        binding.botaoEntrarConsulta.setOnClickListener(v ->
                Snackbar.make(binding.getRoot(), R.string.home_consulta_em_breve, Snackbar.LENGTH_LONG).show());
        binding.botaoSair.setOnClickListener(v -> sair());
    }

    private void abrirAba(@IdRes int idDaAba) {
        NavOptions opcoes = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(R.id.homeFragment, false, true)
                .build();
        NavHostFragment.findNavController(this).navigate(idDaAba, null, opcoes);
    }

    /** D07: mesmo comportamento do Início da psicóloga. */
    private void sair() {
        Lembretes.cancelarTodos(requireContext());
        new UsuarioLogado(requireContext()).sair();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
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