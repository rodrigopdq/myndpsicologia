package br.edu.pucgoias.mynd.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import br.edu.pucgoias.mynd.MainActivity;
import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private static final int TAMANHO_MINIMO_SENHA = 8;

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ajustarMargensDoSistema();
        configurarCliques();
    }

    private void ajustarMargensDoSistema() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets barras = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });
    }

    private void configurarCliques() {
        binding.botaoEntrar.setOnClickListener(v -> entrar());
        binding.botaoCriarConta.setOnClickListener(v ->
                startActivity(new Intent(this, CadastroActivity.class)));
    }

    private void entrar() {
        String email = textoDe(binding.inputEmail).trim();
        String senha = textoDe(binding.inputSenha);

        boolean emailValido = validarEmail(email);
        boolean senhaValida = validarSenha(senha);
        if (!emailValido || !senhaValida) {
            return;
        }

        abrirTelaPrincipal();
    }

    // ===== Validações =====

    private boolean validarEmail(String email) {
        if (email.isEmpty()) {
            binding.campoEmail.setError(getString(R.string.erro_campo_obrigatorio));
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.campoEmail.setError(getString(R.string.erro_email_invalido));
            return false;
        }
        binding.campoEmail.setError(null);
        return true;
    }

    private boolean validarSenha(String senha) {
        if (senha.isEmpty()) {
            binding.campoSenha.setError(getString(R.string.erro_campo_obrigatorio));
            return false;
        }
        if (senha.length() < TAMANHO_MINIMO_SENHA) {
            binding.campoSenha.setError(getString(R.string.erro_senha_curta));
            return false;
        }
        binding.campoSenha.setError(null);
        return true;
    }

    // ===== Navegação e utilitários =====

    private void abrirTelaPrincipal() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private String textoDe(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }
}