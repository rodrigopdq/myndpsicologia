package br.edu.pucgoias.mynd.ui.psicologa;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import br.edu.pucgoias.mynd.databinding.ActivityPsicologaBinding;

/**
 * Tela principal da psicóloga: menu inferior próprio (Início, Sessões, Pacientes, Disponibilidade).
 * O login abre esta Activity quando o perfil é PSICOLOGA; o paciente continua na MainActivity.
 */
public class PsicologaActivity extends AppCompatActivity {

    private ActivityPsicologaBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPsicologaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(barras.left, barras.top, barras.right, 0);
            return insets;
        });

        NavHostFragment navHostFragment = binding.navHostPsicologa.getFragment();
        NavController navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(binding.menuPsicologa, navController);
    }
}
