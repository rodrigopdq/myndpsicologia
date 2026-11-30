package br.edu.pucgoias.mynd.ui.home;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import java.time.LocalTime;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private static final int INICIO_TARDE = 12;
    private static final int INICIO_NOITE = 18;

    private FragmentHomeBinding binding;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentHomeBinding.bind(view);
        mostrarSaudacao();
        configurarCliques();
    }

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

    private void configurarCliques() {
        binding.botaoVerAgenda.setOnClickListener(v -> abrirAba(R.id.agendaFragment));
        binding.atalhoAgendar.setOnClickListener(v -> abrirAba(R.id.agendaFragment));
        binding.atalhoSessoes.setOnClickListener(v -> abrirAba(R.id.sessoesFragment));
        binding.atalhoJornada.setOnClickListener(v -> abrirAba(R.id.jornadaFragment));
    }

    private void abrirAba(@IdRes int idDaAba) {
        NavOptions opcoes = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(R.id.homeFragment, false, true)
                .build();
        NavHostFragment.findNavController(this).navigate(idDaAba, null, opcoes);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}