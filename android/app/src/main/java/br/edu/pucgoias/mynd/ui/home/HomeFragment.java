package br.edu.pucgoias.mynd.ui.home;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentHomeBinding.bind(view);
        configurarCliques();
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