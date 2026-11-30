package br.edu.pucgoias.mynd.ui.psicologa.pacientes;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.FragmentPsiPacientesBinding;
import br.edu.pucgoias.mynd.ui.psicologa.TelaDeLista;

/** Aba Pacientes da psicóloga, com busca por nome. */
public class PacientesFragment extends Fragment {

    /** Espera o usuário parar de digitar antes de chamar a API. */
    private static final long ESPERA_BUSCA_MS = 400;

    private FragmentPsiPacientesBinding binding;
    private PacientesViewModel viewModel;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable buscaPendente;

    private final PacientesAdapter adapter = new PacientesAdapter(paciente ->
            NavHostFragment.findNavController(this).navigate(R.id.prontuarioFragment,
                    ProntuarioFragment.argumentos(paciente.id, paciente.nome)));

    public PacientesFragment() {
        super(R.layout.fragment_psi_pacientes);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentPsiPacientesBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(PacientesViewModel.class);

        binding.listaPacientes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaPacientes.setAdapter(adapter);
        binding.estados.botaoTentarDeNovo.setOnClickListener(v -> viewModel.carregar());

        binding.inputBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable texto) {
                if (buscaPendente != null) {
                    handler.removeCallbacks(buscaPendente);
                }
                buscaPendente = () -> viewModel.buscar(texto.toString());
                handler.postDelayed(buscaPendente, ESPERA_BUSCA_MS);
            }
        });

        viewModel.getPacientes().observe(getViewLifecycleOwner(), estado -> {
            TelaDeLista.mostrar(binding.estados, binding.listaPacientes, estado,
                    getString(R.string.psi_pacientes_vazio));
            adapter.submitList(estado.dados);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (buscaPendente != null) {
            handler.removeCallbacks(buscaPendente);
        }
        binding = null;
    }
}
