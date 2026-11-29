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
import com.google.android.material.textfield.TextInputLayout;

import br.edu.pucgoias.mynd.MainActivity;
import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.ActivityCadastroBinding;
import br.edu.pucgoias.mynd.domain.ValidadorCpf;

public class CadastroActivity extends AppCompatActivity {

    private static final int TAMANHO_MINIMO_NOME = 3;
    private static final int TAMANHO_MINIMO_SENHA = 8;

    private ActivityCadastroBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCadastroBinding.inflate(getLayoutInflater());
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
        binding.botaoVoltar.setOnClickListener(v -> finish());
        binding.botaoJaTenhoConta.setOnClickListener(v -> finish());
        binding.botaoCriarConta.setOnClickListener(v -> criarConta());
    }

    private void criarConta() {
        String nome = textoDe(binding.inputNome).trim();
        String email = textoDe(binding.inputEmail).trim();
        String cpf = somenteDigitos(textoDe(binding.inputCpf));
        String telefone = somenteDigitos(textoDe(binding.inputTelefone));
        String senha = textoDe(binding.inputSenha);

        boolean nomeValido = validarNome(nome);
        boolean emailValido = validarEmail(email);
        boolean cpfValido = validarCpf(cpf);
        boolean telefoneValido = validarTelefone(telefone);
        boolean senhaValida = validarSenha(senha);

        if (nomeValido && emailValido && cpfValido && telefoneValido && senhaValida) {
            abrirTelaPrincipal();
        }
    }

    // ===== Validações =====

    private boolean validarNome(String nome) {
        if (nome.isEmpty()) {
            return mostrarErro(binding.campoNome, R.string.erro_campo_obrigatorio);
        }
        if (nome.length() < TAMANHO_MINIMO_NOME) {
            return mostrarErro(binding.campoNome, R.string.erro_nome_curto);
        }
        return limparErro(binding.campoNome);
    }

    private boolean validarEmail(String email) {
        if (email.isEmpty()) {
            return mostrarErro(binding.campoEmail, R.string.erro_campo_obrigatorio);
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return mostrarErro(binding.campoEmail, R.string.erro_email_invalido);
        }
        return limparErro(binding.campoEmail);
    }

    private boolean validarCpf(String cpf) {
        if (cpf.isEmpty()) {
            return mostrarErro(binding.campoCpf, R.string.erro_campo_obrigatorio);
        }
        if (!ValidadorCpf.ehValido(cpf)) {
            return mostrarErro(binding.campoCpf, R.string.erro_cpf_invalido);
        }
        return limparErro(binding.campoCpf);
    }

    private boolean validarTelefone(String telefone) {
        if (telefone.isEmpty()) {
            return mostrarErro(binding.campoTelefone, R.string.erro_campo_obrigatorio);
        }
        if (telefone.length() < 10 || telefone.length() > 11) {
            return mostrarErro(binding.campoTelefone, R.string.erro_telefone_invalido);
        }
        return limparErro(binding.campoTelefone);
    }

    private boolean validarSenha(String senha) {
        if (senha.length() < TAMANHO_MINIMO_SENHA) {
            return mostrarErro(binding.campoSenha, R.string.erro_senha_curta);
        }
        return limparErro(binding.campoSenha);
    }

    private boolean mostrarErro(TextInputLayout campo, int mensagem) {
        campo.setError(getString(mensagem));
        return false;
    }

    private boolean limparErro(TextInputLayout campo) {
        campo.setError(null);
        return true;
    }

    // ===== Navegação e utilitários =====

    private void abrirTelaPrincipal() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private String textoDe(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }

    private String somenteDigitos(String texto) {
        return texto.replaceAll("\\D", "");
    }
}