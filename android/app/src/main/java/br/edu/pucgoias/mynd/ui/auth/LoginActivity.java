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

import br.edu.pucgoias.mynd.MainActivity;
import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.local.UsuarioLogado;
import br.edu.pucgoias.mynd.data.remoto.ClienteApi;
import br.edu.pucgoias.mynd.data.remoto.dto.ErroResposta;
import br.edu.pucgoias.mynd.data.remoto.dto.LoginRequest;
import br.edu.pucgoias.mynd.data.remoto.dto.TokenResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.UsuarioResumo;
import br.edu.pucgoias.mynd.databinding.ActivityLoginBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    /** Enviado pelo ClienteApi quando a API responde 401 com o token vencido. */
    public static final String EXTRA_SESSAO_EXPIRADA = "sessao_expirada";

    private static final int TAMANHO_MINIMO_SENHA = 8;
    private static final int HTTP_NAO_AUTENTICADO = 401;

    private ActivityLoginBinding binding;
    private UsuarioLogado usuarioLogado;
    private Snackbar avisoEspera;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        usuarioLogado = new UsuarioLogado(this);

        // Já logado com token válido: vai direto para o app, sem mostrar o login.
        if (usuarioLogado.estaLogado() && UsuarioResumo.PACIENTE.equals(usuarioLogado.getPerfil())) {
            abrirTelaPrincipal();
            return;
        }

        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ajustarMargensDoSistema();
        configurarCliques();

        if (getIntent().getBooleanExtra(EXTRA_SESSAO_EXPIRADA, false)) {
            mostrarMensagem(getString(R.string.aviso_sessao_expirada));
        }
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

        mostrarCarregando(true);
        ClienteApi.get(this).login(new LoginRequest(email, senha)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<TokenResponse> call,
                                   @NonNull Response<TokenResponse> resposta) {
                if (isDestroyed()) {
                    return;
                }
                mostrarCarregando(false);
                if (resposta.isSuccessful() && resposta.body() != null) {
                    tratarLoginOk(resposta.body());
                } else if (resposta.code() == HTTP_NAO_AUTENTICADO) {
                    binding.campoSenha.setError(getString(R.string.erro_login_invalido));
                } else {
                    mostrarMensagemDaApi(ClienteApi.lerErro(resposta));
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

    /** Por enquanto só o paciente tem telas; a psicóloga recebe um aviso. */
    private void tratarLoginOk(TokenResponse resposta) {
        if (!UsuarioResumo.PACIENTE.equals(resposta.usuario.perfil)) {
            mostrarMensagem(getString(R.string.aviso_area_psicologa));
            return;
        }
        usuarioLogado.salvar(resposta);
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

    // ===== Estado da tela =====

    /** Mostra o progresso e trava os campos para não enviar duas vezes. */
    private void mostrarCarregando(boolean carregando) {
        binding.progressoLogin.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.botaoEntrar.setEnabled(!carregando);
        binding.botaoCriarConta.setEnabled(!carregando);
        binding.inputEmail.setEnabled(!carregando);
        binding.inputSenha.setEnabled(!carregando);

        if (carregando) {
            avisoEspera = Snackbar.make(binding.getRoot(),
                    R.string.aviso_servidor_acordando, Snackbar.LENGTH_INDEFINITE);
            avisoEspera.show();
        } else if (avisoEspera != null) {
            avisoEspera.dismiss();
            avisoEspera = null;
        }
    }

    private void mostrarMensagemDaApi(ErroResposta erro) {
        boolean temMensagem = erro != null && erro.mensagem != null;
        mostrarMensagem(temMensagem ? erro.mensagem : getString(R.string.erro_inesperado));
    }

    private void mostrarMensagem(String texto) {
        Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_LONG).show();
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