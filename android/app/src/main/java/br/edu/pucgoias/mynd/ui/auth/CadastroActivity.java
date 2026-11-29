package br.edu.pucgoias.mynd.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Map;

import br.edu.pucgoias.mynd.MainActivity;
import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.data.remoto.ClienteApi;
import br.edu.pucgoias.mynd.data.remoto.dto.CadastroRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import br.edu.pucgoias.mynd.data.remoto.dto.TokenResponse;
import br.edu.pucgoias.mynd.databinding.ActivityCadastroBinding;
import br.edu.pucgoias.mynd.domain.ValidadorCpf;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CadastroActivity extends AppCompatActivity {

    private static final int TAMANHO_MINIMO_NOME = 3;
    private static final int TAMANHO_MINIMO_SENHA = 8;

    private ActivityCadastroBinding binding;
    private Snackbar avisoEspera;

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
        if (!nomeValido || !emailValido || !cpfValido || !telefoneValido || !senhaValida) {
            return;
        }

        mostrarCarregando(true);
        CadastroRequest corpo = new CadastroRequest(nome, email, cpf, telefone, senha);
        ClienteApi.get(this).cadastrar(corpo).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<TokenResponse> call,
                                   @NonNull Response<TokenResponse> resposta) {
                if (isDestroyed()) {
                    return;
                }
                mostrarCarregando(false);
                if (resposta.isSuccessful() && resposta.body() != null) {
                    // A API já devolve o token: a pessoa entra logada, sem passar pelo login.
                    new UsuarioLogado(CadastroActivity.this).salvar(resposta.body());
                    abrirTelaPrincipal();
                } else {
                    tratarErroDaApi(ClienteApi.lerErro(resposta));
                }
            }

            @Override
            public void onFailure(@NonNull Call<TokenResponse> call, @NonNull Throwable erro) {
                if (isDestroyed()) {
                    return;
                }
                mostrarCarregando(false);
                mostrarMensagem(getString(R.string.erro_sem_conexao));
            }
        });
    }

    // ===== Erros vindos da API =====

    /** Coloca a mensagem da API no campo certo (contrato 3.2). */
    private void tratarErroDaApi(ErroResposta erro) {
        if (erro == null || erro.codigo == null) {
            mostrarMensagem(getString(R.string.erro_inesperado));
            return;
        }
        switch (erro.codigo) {
            case "EMAIL_EM_USO":
                binding.campoEmail.setError(erro.mensagem);
                break;
            case "CPF_EM_USO":
                binding.campoCpf.setError(erro.mensagem);
                break;
            case "VALIDACAO":
                mostrarErrosDosCampos(erro.campos);
                break;
            default:
                mostrarMensagem(erro.mensagem != null ? erro.mensagem : getString(R.string.erro_inesperado));
        }
    }

    /** Ex.: {"cpf": "CPF inválido.", "telefone": "..."} → mensagem em cada campo. */
    private void mostrarErrosDosCampos(Map<String, String> campos) {
        if (campos == null || campos.isEmpty()) {
            mostrarMensagem(getString(R.string.erro_inesperado));
            return;
        }
        for (Map.Entry<String, String> campo : campos.entrySet()) {
            TextInputLayout layout = campoPeloNome(campo.getKey());
            if (layout != null) {
                layout.setError(campo.getValue());
            }
        }
    }

    /** Liga o nome do campo no JSON ao campo da tela. */
    private TextInputLayout campoPeloNome(String nome) {
        switch (nome) {
            case "nome":
                return binding.campoNome;
            case "email":
                return binding.campoEmail;
            case "cpf":
                return binding.campoCpf;
            case "telefone":
                return binding.campoTelefone;
            case "senha":
                return binding.campoSenha;
            default:
                return null;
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

    // ===== Estado da tela =====

    private void mostrarCarregando(boolean carregando) {
        binding.progressoCadastro.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.botaoCriarConta.setEnabled(!carregando);
        binding.botaoJaTenhoConta.setEnabled(!carregando);
        binding.botaoVoltar.setEnabled(!carregando);

        if (carregando) {
            avisoEspera = Snackbar.make(binding.getRoot(),
                    R.string.aviso_servidor_acordando, Snackbar.LENGTH_INDEFINITE);
            avisoEspera.show();
        } else if (avisoEspera != null) {
            avisoEspera.dismiss();
            avisoEspera = null;
        }
    }

    private void mostrarMensagem(String texto) {
        Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_LONG).show();
    }

    // ===== Navegação e utilitários =====

    /** Limpa a pilha: o botão voltar não leva de volta ao cadastro nem ao login. */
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